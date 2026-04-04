package back_spicytechzz.backend.service;

import back_spicytechzz.backend.model.Pedido;
import back_spicytechzz.backend.model.PedidoItem;
import org.springframework.stereotype.Service;
import sibModel.*;
import sendinblue.ApiClient;
import sendinblue.auth.ApiKeyAuth;
import sibApi.TransactionalEmailsApi;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Servicio de Email usando Brevo API v3 (sib-api-v3-sdk v7.0.0)
 * Sistema ÚNICO para correos transaccionales
 *
 * Flujo:
 * 1. Lee BREVO_API_KEY de variables de entorno (System.getenv)
 * 2. Valida que la API Key esté presente
 * 3. Usa TransactionalEmailsApi para enviar
 */
@Service
public class EmailService {

    private final String brevoApiKey;
    private static final String EMAIL_REMITENTE = "spicytechzz@gmail.com";
    private static final String NOMBRE_REMITENTE = "SpicyTechzz";

    public EmailService() {
        // Lee directamente de la variable de entorno en Railway
        // Esto SIEMPRE funciona porque se lee en runtime, no en compilación
        this.brevoApiKey = System.getenv("BREVO_API_KEY");

        if (brevoApiKey == null || brevoApiKey.isEmpty()) {
            System.err.println("");
            System.err.println("⚠️  ADVERTENCIA CRÍTICA: BREVO_API_KEY NO CONFIGURADA");
            System.err.println("────────────────────────────────────────────────────");
            System.err.println("   El servicio de email NO funcionará hasta que");
            System.err.println("   configures la variable de entorno BREVO_API_KEY");
            System.err.println("");
            System.err.println("   📍 En Railway:");
            System.err.println("   1. Ve a Variables → Environment");
            System.err.println("   2. Agrega: BREVO_API_KEY = tu_api_key_de_brevo");
            System.err.println("   3. Redeploy la aplicación");
            System.err.println("────────────────────────────────────────────────────");
            System.err.println("");
        } else {
            String preview = brevoApiKey.substring(0, Math.min(12, brevoApiKey.length())) + "...";
            System.out.println("✅ Brevo API Key cargada: " + preview);
        }
    }

    /**
     * Obtiene una instancia configurada de TransactionalEmailsApi
     */
    private TransactionalEmailsApi getApiInstance() {
        if (brevoApiKey == null || brevoApiKey.isEmpty()) {
            throw new IllegalStateException("BREVO_API_KEY no está configurada");
        }

        ApiClient client = new ApiClient();
        ApiKeyAuth apiKeyAuth = (ApiKeyAuth) client.getAuthentication("api-key");
        apiKeyAuth.setApiKey(brevoApiKey);

        return new TransactionalEmailsApi(client);
    }

    /**
     * Envía correo de confirmación de pedido
     */
    public void enviarCorreoConfirmacion(Pedido pedido, String emailDestino, String nombreDestino,
            String codigoAutorizacion) {
        try {
            NumberFormat formatoChile = NumberFormat.getInstance(new Locale("es", "CL"));

            StringBuilder htmlBody = new StringBuilder();
            htmlBody.append("<div style='font-family: Arial, sans-serif; background: #f9fafb; padding: 20px;'>");
            htmlBody.append(
                    "<div style='max-width: 600px; margin: 0 auto; background: white; padding: 20px; border-radius: 8px;'>");
            htmlBody.append("<h2 style='color: #1f2937;'>¡Hola, ").append(nombreDestino).append("!</h2>");
            htmlBody.append("<p style='color: #6b7280;'>Tu pedido <strong>#").append(pedido.getId())
                    .append("</strong> ha sido recibido correctamente.</p>");

            htmlBody.append("<h3 style='color: #1f2937; margin-top: 20px;'>Artículos ordenados:</h3>");
            htmlBody.append("<ul style='color: #6b7280;'>");
            for (PedidoItem item : pedido.getItems()) {
                htmlBody.append("<li>").append(item.getCantidad()).append("x ")
                        .append(item.getProducto().getNombre()).append(" - $")
                        .append(formatoChile.format(item.getPrecioUnitario()))
                        .append("</li>");
            }
            htmlBody.append("</ul>");

            htmlBody.append("<h3 style='color: #1f2937; border-top: 1px solid #e5e7eb; padding-top: 15px;'>Total: $")
                    .append(formatoChile.format(pedido.getTotal())).append("</h3>");

            htmlBody.append("<p style='color: #9ca3af; font-size: 12px; margin-top: 20px;'>");
            htmlBody.append("Código de autorización: ").append(codigoAutorizacion);
            htmlBody.append("</p>");
            htmlBody.append("</div></div>");

            TransactionalEmailsApi apiInstance = getApiInstance();
            enviar(emailDestino, nombreDestino, "Confirmación de Pedido - SpicyTechzz", htmlBody.toString(),
                    apiInstance);

            System.out.println("✅ Correo de confirmación enviado a: " + emailDestino);
        } catch (Exception e) {
            System.err.println("❌ Error al enviar confirmación: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Envía correo de recuperación de contraseña
     */
    public void enviarCorreoRecuperacion(String emailDestino, String nuevaPassword) {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("📧 ENVIANDO CORREO DE RECUPERACIÓN");
        System.out.println("=".repeat(50));
        System.out.println("📬 Destinatario: " + emailDestino);
        System.out.println("🔑 API Key presente: " + (brevoApiKey != null && !brevoApiKey.isEmpty() ? "✅ SÍ" : "❌ NO"));
        System.out.println("=".repeat(50) + "\n");

        try {
            if (brevoApiKey == null || brevoApiKey.isEmpty()) {
                throw new IllegalStateException(
                        "BREVO_API_KEY no configurada. Verifica las variables de entorno en Railway.");
            }

            String html = "<div style='font-family: Arial, sans-serif; background: #f9fafb; padding: 20px;'>"
                    + "<div style='max-width: 600px; margin: 0 auto; background: white; padding: 30px; border-radius: 8px; border-left: 4px solid #f59e0b;'>"
                    + "<h2 style='color: #1f2937;'>🔐 Recuperación de Contraseña</h2>"
                    + "<p style='color: #6b7280;'>Has solicitado una nueva contraseña para tu cuenta en <strong>SpicyTechzz</strong>.</p>"
                    + "<div style='background: #fef3c7; border: 1px solid #fbbf24; padding: 15px; border-radius: 6px; margin: 20px 0;'>"
                    + "<p style='color: #92400e; margin: 0;'><strong>Tu contraseña temporal es:</strong></p>"
                    + "<p style='color: #b45309; font-size: 18px; font-weight: bold; margin: 10px 0; font-family: monospace;'>"
                    + nuevaPassword + "</p>"
                    + "</div>"
                    + "<p style='color: #ef4444;'><strong>⚠️ Por seguridad:</strong></p>"
                    + "<ul style='color: #6b7280;'>"
                    + "<li>Cámbiala inmediatamente después de iniciar sesión</li>"
                    + "<li>No compartas este correo con nadie</li>"
                    + "<li>Esta contraseña expira en 24 horas</li>"
                    + "</ul>"
                    + "<p style='color: #9ca3af; font-size: 12px; margin-top: 20px; border-top: 1px solid #e5e7eb; padding-top: 15px;'>"
                    + "Si no solicitaste este cambio, ignora este mensaje."
                    + "</p>"
                    + "</div></div>";

            TransactionalEmailsApi apiInstance = getApiInstance();
            enviar(emailDestino, "Usuario SpicyTechzz", "🔐 Nueva Contraseña Temporal", html, apiInstance);

            System.out.println("✅ ÉXITO: Correo de recuperación enviado a Brevo");
        } catch (Exception e) {
            System.err.println("❌ ERROR en EmailService: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Método privado que maneja el envío real a Brevo
     */
    private void enviar(String toEmail, String toName, String subject, String htmlContent, TransactionalEmailsApi api)
            throws Exception {
        SendSmtpEmail sendSmtpEmail = new SendSmtpEmail();

        // Remitente
        sendSmtpEmail.setSender(new SendSmtpEmailSender()
                .name(NOMBRE_REMITENTE)
                .email(EMAIL_REMITENTE));

        // Destinatario
        List<SendSmtpEmailTo> toList = new ArrayList<>();
        toList.add(new SendSmtpEmailTo().email(toEmail).name(toName));
        sendSmtpEmail.setTo(toList);

        // Contenido
        sendSmtpEmail.setSubject(subject);
        sendSmtpEmail.setHtmlContent(htmlContent);

        // Envía a Brevo
        api.sendTransacEmail(sendSmtpEmail);
    }
}
