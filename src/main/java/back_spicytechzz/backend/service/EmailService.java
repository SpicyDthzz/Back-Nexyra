package back_spicytechzz.backend.service;

import back_spicytechzz.backend.model.Pedido;
import back_spicytechzz.backend.model.PedidoItem;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

// IMPORTS CORREGIDOS PARA BREVO v7.0.0
import sibModel.*;
import sendinblue.ApiClient;
import sendinblue.Configuration;
import sendinblue.auth.ApiKeyAuth;
import sibApi.TransactionalEmailsApi; // <--- Cambió de 'api' a 'sibApi'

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

    public void enviarCorreoConfirmacion(Pedido pedido, String emailDestino, String nombreDestino,
            String codigoAutorizacion) {
        configurarCliente();
        TransactionalEmailsApi apiInstance = new TransactionalEmailsApi();
        NumberFormat formatoChile = NumberFormat.getInstance(new Locale("es", "CL"));

        StringBuilder htmlBody = new StringBuilder();
        htmlBody.append("<div style='font-family: Arial, sans-serif; color: #333;'>");
        htmlBody.append("<h2 style='color: #7c3aed;'>¡Hola, ").append(nombreDestino).append("!</h2>");
        htmlBody.append("<p>Tu pedido <strong>#").append(pedido.getId()).append("</strong> está confirmado.</p>");
        htmlBody.append("<ul>");
        for (PedidoItem item : pedido.getItems()) {
            htmlBody.append("<li>").append(item.getCantidad()).append("x ")
                    .append(item.getProducto().getNombre()).append("</li>");
        }
        htmlBody.append("</ul>");
        htmlBody.append("<h3>Total: $").append(formatoChile.format(pedido.getTotal())).append("</h3>");
        htmlBody.append("</div>");

        enviar(emailDestino, nombreDestino, "¡Pedido Confirmado! - SpicyTechzz", htmlBody.toString(), apiInstance);
    }

    public void enviarCorreoRecuperacion(String emailDestino, String nuevaPassword) {
        configurarCliente();
        TransactionalEmailsApi apiInstance = new TransactionalEmailsApi();

        String html = "<div style='font-family: Arial;'>" +
                "<h2>Recuperación de contraseña</h2>" +
                "<p>Tu nueva clave es: <strong>" + nuevaPassword + "</strong></p>" +
                "</div>";

        enviar(emailDestino, "Usuario SpicyTechzz", "Recuperación de contraseña", html, apiInstance);
    }

    private void configurarCliente() {
        ApiClient defaultClient = Configuration.getDefaultApiClient();
        ApiKeyAuth apiKey = (ApiKeyAuth) defaultClient.getAuthentication("api-key");
        apiKey.setApiKey(brevoApiKey);
    }

    private void enviar(String toEmail, String toName, String subject, String htmlContent, TransactionalEmailsApi api) {
        SendSmtpEmail sendSmtpEmail = new SendSmtpEmail();

        // REMITENTE: spicytechzz@gmail.com (Asegúrate de haberlo validado en Brevo)
        sendSmtpEmail.setSender(new SendSmtpEmailSender().name("SpicyTechzz").email("spicytechzz@gmail.com"));

        // DESTINATARIO
        List<SendSmtpEmailTo> toList = new ArrayList<>();
        toList.add(new SendSmtpEmailTo().email(toEmail).name(toName));
        sendSmtpEmail.setTo(toList);

        sendSmtpEmail.setSubject(subject);
        sendSmtpEmail.setHtmlContent(htmlContent);

        try {
            api.sendTransacEmail(sendSmtpEmail);
            System.out.println("Correo enviado exitosamente vía Brevo.");
        } catch (Exception e) {
            System.err.println("Error al enviar con Brevo: " + e.getMessage());
        }
    }
}