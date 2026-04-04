package back_spicytechzz.backend.service;

import back_spicytechzz.backend.model.Pedido;
import back_spicytechzz.backend.model.PedidoItem;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import sibModel.*;
import sendinblue.ApiClient;
import sendinblue.auth.ApiKeyAuth;
import sibApi.TransactionalEmailsApi;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class EmailService {

    private final String brevoApiKey;

    public EmailService(@Value("${app.brevo.key}") String brevoApiKey) {
        this.brevoApiKey = brevoApiKey;
    }

    private TransactionalEmailsApi getApi() {
        // 1. Creamos un cliente nuevo manual
        ApiClient client = new ApiClient();

        // 2. Configuramos la llave directamente
        ApiKeyAuth apiKeyAuth = (ApiKeyAuth) client.getAuthentication("api-key");
        apiKeyAuth.setApiKey(brevoApiKey);

        // 3. Pasamos el 'client' configurado
        return new TransactionalEmailsApi(client);
    }

    public void enviarCorreoConfirmacion(Pedido pedido, String emailDestino, String nombreDestino,
            String codigoAutorizacion) {
        try {
            TransactionalEmailsApi apiInstance = getApi();
            NumberFormat formatoChile = NumberFormat.getInstance(new Locale("es", "CL"));

            StringBuilder htmlBody = new StringBuilder();
            htmlBody.append("<div style='font-family: Arial, sans-serif;'>");
            htmlBody.append("<h2>¡Hola, ").append(nombreDestino).append("!</h2>");
            htmlBody.append("<p>Tu pedido <strong>#").append(pedido.getId()).append("</strong> ha sido recibido.</p>");
            htmlBody.append("<ul>");
            for (PedidoItem item : pedido.getItems()) {
                htmlBody.append("<li>").append(item.getCantidad()).append("x ")
                        .append(item.getProducto().getNombre()).append("</li>");
            }
            htmlBody.append("</ul>");
            htmlBody.append("<h3>Total: $").append(formatoChile.format(pedido.getTotal())).append("</h3>");
            htmlBody.append("</div>");

            enviar(emailDestino, nombreDestino, "Confirmación de Pedido - SpicyTechzz", htmlBody.toString(),
                    apiInstance);
        } catch (Exception e) {
            System.err.println("Error al enviar confirmación: " + e.getMessage());
        }
    }

    public void enviarCorreoRecuperacion(String emailDestino, String nuevaPassword) {
        // --- DIAGNÓSTICO: Esto nos dirá si la variable BREVO_API_KEY está llegando al
        // servidor ---
        String estadoLlave = (brevoApiKey == null || brevoApiKey.isEmpty()) ? "VACÍA"
                : brevoApiKey.substring(0, 4) + "...";
        System.out.println("DEBUG: Iniciando envío a " + emailDestino);
        System.out.println("DEBUG: Estado de la API Key: " + estadoLlave);

        try {
            TransactionalEmailsApi apiInstance = getApi();
            String html = "<div style='font-family: Arial;'> " +
                    "<h2>Recuperación de contraseña</h2>" +
                    "<p>Has solicitado una nueva clave para tu cuenta en SpicyTechzz.</p>" +
                    "<p>Tu nueva contraseña temporal es: <strong>" + nuevaPassword + "</strong></p>" +
                    "<p>Por seguridad, cámbiala apenas inicies sesión.</p></div>";

            enviar(emailDestino, "Usuario SpicyTechzz", "Nueva Contraseña Temporal", html, apiInstance);
            System.out.println("¡EXITO!: Correo de recuperación enviado a Brevo");
        } catch (Exception e) {
            // Si sale 'Unauthorized', es porque Brevo rechaza la llave
            System.err.println("DEBUG ERROR en EmailService: " + e.getMessage());
        }
    }

    private void enviar(String toEmail, String toName, String subject, String htmlContent, TransactionalEmailsApi api)
            throws Exception {
        SendSmtpEmail sendSmtpEmail = new SendSmtpEmail();
        sendSmtpEmail.setSender(new SendSmtpEmailSender().name("SpicyTechzz").email("spicytechzz@gmail.com"));

        List<SendSmtpEmailTo> toList = new ArrayList<>();
        toList.add(new SendSmtpEmailTo().email(toEmail).name(toName));
        sendSmtpEmail.setTo(toList);

        sendSmtpEmail.setSubject(subject);
        sendSmtpEmail.setHtmlContent(htmlContent);
        api.sendTransacEmail(sendSmtpEmail);
    }
}