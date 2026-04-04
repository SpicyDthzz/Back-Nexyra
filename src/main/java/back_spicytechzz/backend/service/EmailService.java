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

    private final String brevoApiKey;

    public EmailService(@Value("${BREVO_API_KEY}") String brevoApiKey) {
        this.brevoApiKey = brevoApiKey;
    }

    private TransactionalEmailsApi getApi() {
        ApiClient defaultClient = Configuration.getDefaultApiClient();
        ApiKeyAuth apiKey = (ApiKeyAuth) defaultClient.getAuthentication("api-key");
        apiKey.setApiKey(brevoApiKey);
        return new TransactionalEmailsApi();
    }

    public void enviarCorreoConfirmacion(Pedido pedido, String emailDestino, String nombreDestino,
            String codigoAutorizacion) {
        try {
            TransactionalEmailsApi apiInstance = getApi();
            // ... (resto de tu lógica de HTML igual)
            enviar(emailDestino, nombreDestino, "Pedido Confirmado", "Cuerpo HTML", apiInstance);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void enviarCorreoRecuperacion(String emailDestino, String nuevaPassword) {
        System.out.println("DEBUG: Intentando enviar correo a " + emailDestino);
        try {
            TransactionalEmailsApi apiInstance = getApi();
            String html = "<h2>Tu nueva clave es: " + nuevaPassword + "</h2>";
            enviar(emailDestino, "Usuario", "Recuperación de contraseña", html, apiInstance);
            System.out.println("DEBUG: Correo enviado a Brevo con éxito");
        } catch (Exception e) {
            System.err.println("DEBUG ERROR: " + e.getMessage());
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