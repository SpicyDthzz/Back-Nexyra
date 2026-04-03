package back_spicytechzz.backend.service;

import back_spicytechzz.backend.model.Pedido;
import back_spicytechzz.backend.model.PedidoItem; // Ahora sí lo usamos
import com.resend.Resend;
import com.resend.services.emails.model.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.text.NumberFormat;
import java.util.Locale;

@Service
public class EmailService {

    private final String resendApiKey;

    public EmailService(@Value("${RESEND_API_KEY}") String resendApiKey) {
        this.resendApiKey = resendApiKey;
    }

    public void enviarCorreoConfirmacion(Pedido pedido, String emailDestino, String nombreDestino,
            String codigoAutorizacion) {
        Resend resend = new Resend(resendApiKey);
        NumberFormat formatoChile = NumberFormat.getInstance(new Locale("es", "CL"));

        StringBuilder htmlBody = new StringBuilder();
        htmlBody.append("<div style='font-family: Arial, sans-serif; color: #333;'>");
        htmlBody.append("<h2 style='color: #7c3aed;'>¡Hola, ").append(nombreDestino).append("!</h2>");
        htmlBody.append("<p>Tu pedido <strong>#").append(pedido.getId()).append("</strong> está confirmado.</p>");
        htmlBody.append("<p><strong>Autorización:</strong> ").append(codigoAutorizacion).append("</p>");

        htmlBody.append("<h3 style='border-bottom: 2px solid #7c3aed;'>Resumen de compra</h3><ul>");
        for (PedidoItem item : pedido.getItems()) {
            htmlBody.append("<li>")
                    .append(item.getCantidad()).append("x ")
                    .append(item.getProducto().getNombre())
                    .append(" - $").append(formatoChile.format(item.getSubtotal()))
                    .append("</li>");
        }
        htmlBody.append("</ul>");
        htmlBody.append("<h3>Total: $").append(formatoChile.format(pedido.getTotal())).append("</h3>");
        htmlBody.append("</div>");

        CreateEmailOptions options = CreateEmailOptions.builder()
                .from("onboarding@resend.dev")
                .to(emailDestino)
                .subject("¡Pedido Confirmado! - SpicyTechzz 🌶️💻")
                .html(htmlBody.toString())
                .build();

        try {
            resend.emails().send(options);
            System.out.println("Correo enviado con éxito.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void enviarCorreoRecuperacion(String emailDestino, String nuevaPassword) {
        Resend resend = new Resend(resendApiKey);

        String html = "<div style='font-family: Arial, sans-serif;'>" +
                "<h2 style='color: #7c3aed;'>Recuperación de contraseña</h2>" +
                "<p>Tu nueva clave temporal es: <strong style='font-size: 1.2rem;'>" + nuevaPassword + "</strong></p>" +
                "</div>";

        CreateEmailOptions options = CreateEmailOptions.builder()
                .from("onboarding@resend.dev")
                .to(emailDestino)
                .subject("Recuperación de contraseña - SpicyTechzz")
                .html(html)
                .build();

        try {
            resend.emails().send(options);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}