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

    public EmailService(@Value("${BREVO_API_KEY}") String brevoApiKey) {
        this.brevoApiKey = brevoApiKey;
    }

    // MÉTODO CORREGIDO: Crea el cliente manualmente para evitar el error Null
    private TransactionalEmailsApi getApi() {
        // 1. CREAMOS un cliente nuevo manual (esto evita que sea 'null')
        ApiClient client = new ApiClient();

        // 2. Configuramos la llave directamente en ese cliente
        ApiKeyAuth apiKeyAuth = (ApiKeyAuth) client.getAuthentication("api-key");
        apiKeyAuth.setApiKey(brevoApiKey);

        // 3. ¡VITAL!: Le pasamos el 'client' a la API.
        // Si no le pasas 'client', la API no sabe cuál es tu llave.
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
        System.out.println("DEBUG: Iniciando envío a " + emailDestino);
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