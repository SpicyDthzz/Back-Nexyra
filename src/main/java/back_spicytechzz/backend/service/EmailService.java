package back_spicytechzz.backend.service;

import back_spicytechzz.backend.model.Pedido;
import back_spicytechzz.backend.model.PedidoItem;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import sibModel.*;
import sendinblue.ApiClient;
import sendinblue.Configuration;
import sendinblue.auth.ApiKeyAuth;
import sibApi.TransactionalEmailsApi;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class EmailService {

    @Value("${BREVO_API_KEY}")
    private String brevoApiKey;

    public void enviarCorreoConfirmacion(Pedido pedido, String emailDestino, String nombreDestino,
            String codigoAutorizacion) {
        System.out.println("DEBUG: Iniciando envío de confirmación para pedido #" + pedido.getId());

        try {
            TransactionalEmailsApi apiInstance = obtenerApi();
            NumberFormat formatoChile = NumberFormat.getInstance(new Locale("es", "CL"));

            StringBuilder htmlBody = new StringBuilder();
            htmlBody.append("<div style='font-family: Arial, sans-serif;'>");
            htmlBody.append("<h2>¡Hola, ").append(nombreDestino).append("!</h2>");
            htmlBody.append("<p>Tu pedido <strong>#").append(pedido.getId()).append("</strong> está confirmado.</p>");
            htmlBody.append("<h3>Total: $").append(formatoChile.format(pedido.getTotal())).append("</h3>");
            htmlBody.append("</div>");

            ejecutarEnvio(emailDestino, nombreDestino, "¡Pedido Confirmado! - SpicyTechzz", htmlBody.toString(),
                    apiInstance);
        } catch (Exception e) {
            System.err.println("DEBUG ERROR: Falló la preparación del correo de pedido: " + e.getMessage());
        }
    }

    public void enviarCorreoRecuperacion(String emailDestino, String nuevaPassword) {
        System.out.println("DEBUG: Iniciando recuperación de clave para: " + emailDestino);

        try {
            TransactionalEmailsApi apiInstance = obtenerApi();

            String html = "<h2>Tu nueva clave es: " + nuevaPassword + "</h2>";

            ejecutarEnvio(emailDestino, "Usuario SpicyTechzz", "Recuperación de contraseña", html, apiInstance);
        } catch (Exception e) {
            System.err.println("DEBUG ERROR: Falló la preparación de recuperación: " + e.getMessage());
        }
    }

    // Método mejorado para inicializar la API
    private TransactionalEmailsApi obtenerApi() {
        if (brevoApiKey == null || brevoApiKey.isEmpty()) {
            throw new RuntimeException("La BREVO_API_KEY no está configurada en las variables de entorno.");
        }
        ApiClient client = Configuration.getDefaultApiClient();
        ApiKeyAuth apiKeyAuth = (ApiKeyAuth) client.getAuthentication("api-key");
        apiKeyAuth.setApiKey(brevoApiKey);
        return new TransactionalEmailsApi(client);
    }

    private void ejecutarEnvio(String toEmail, String toName, String subject, String htmlContent,
            TransactionalEmailsApi api) {
        SendSmtpEmail email = new SendSmtpEmail();

        email.setSender(new SendSmtpEmailSender().name("SpicyTechzz").email("spicytechzz@gmail.com"));

        List<SendSmtpEmailTo> toList = new ArrayList<>();
        toList.add(new SendSmtpEmailTo().email(toEmail).name(toName));
        email.setTo(toList);

        email.setSubject(subject);
        email.setHtmlContent(htmlContent);

        try {
            System.out.println("DEBUG: Intentando llamar a la API de Brevo...");
            api.sendTransacEmail(email);
            System.out.println("¡EXITO!: Correo enviado correctamente a " + toEmail);
        } catch (Exception e) {
            System.err.println("DEBUG ERROR API: Brevo rechazó el envío. Motivo: " + e.getMessage());
            e.printStackTrace();
        }
    }
}