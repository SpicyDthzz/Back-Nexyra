package back_spicytechzz.backend.service;

import back_spicytechzz.backend.model.Pedido;
import back_spicytechzz.backend.model.PedidoItem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.text.NumberFormat;
import java.util.Locale;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String remitente;

    public void enviarCorreoConfirmacion(Pedido pedido, String emailDestino, String nombreDestino,
            String codigoAutorizacion) {
        try {
            MimeMessage mensaje = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mensaje, true, "UTF-8");

            helper.setFrom(remitente);
            helper.setTo(emailDestino);
            helper.setSubject("¡Pedido Confirmado! - SpicyTechzz 🌶️💻");

            // ─── Formateador de moneda para Chile (ej: 35.000) ───
            NumberFormat formatoChile = NumberFormat.getInstance(new Locale("es", "CL"));

            // Armamos el cuerpo del correo en HTML
            StringBuilder htmlBody = new StringBuilder();
            htmlBody.append("<div style='font-family: Arial, sans-serif; color: #333;'>");
            htmlBody.append("<h2 style='color: #7c3aed;'>¡Hola, ").append(nombreDestino).append("!</h2>");
            htmlBody.append("<p>Tu pago ha sido procesado con éxito y tu pedido está <strong>CONFIRMADO</strong>.</p>");
            htmlBody.append("<p><strong>Código de Autorización:</strong> ").append(codigoAutorizacion).append("</p>");
            htmlBody.append("<p><strong>ID del Pedido:</strong> #").append(pedido.getId()).append("</p>");

            htmlBody.append(
                    "<h3 style='border-bottom: 2px solid #7c3aed; padding-bottom: 5px;'>Resumen de tu compra</h3>");
            htmlBody.append("<ul>");

            for (PedidoItem item : pedido.getItems()) {
                htmlBody.append("<li>")
                        .append(item.getCantidad()).append("x ")
                        .append(item.getProducto().getNombre())
                        // Aplicamos el formato aquí
                        .append(" - $").append(formatoChile.format(item.getSubtotal()))
                        .append("</li>");
            }

            htmlBody.append("</ul>");
            // Y aplicamos el formato en el total aquí
            htmlBody.append("<h3><strong>Total pagado: $").append(formatoChile.format(pedido.getTotal()))
                    .append("</strong></h3>");

            htmlBody.append(
                    "<p>Puedes hacer el seguimiento de tu pedido en nuestra web ingresando a la sección <em>Estado de Envío</em>.</p>");
            htmlBody.append("<p>¡Gracias por confiar en SpicyTechzz!</p>");
            htmlBody.append("</div>");

            helper.setText(htmlBody.toString(), true); // El 'true' indica que es HTML

            mailSender.send(mensaje);
            System.out.println("Correo de confirmación enviado exitosamente a: " + emailDestino);

        } catch (MessagingException e) {
            System.err.println("Error al enviar el correo de confirmación: " + e.getMessage());
        }

    }

    public void enviarCorreoRecuperacion(String emailDestino, String nuevaPassword) {
        try {
            MimeMessage mensaje = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mensaje, true, "UTF-8");

            helper.setFrom(remitente);
            helper.setTo(emailDestino);
            helper.setSubject("Recuperación de contraseña - SpicyTechzz");

            StringBuilder htmlBody = new StringBuilder();
            htmlBody.append("<div style='font-family: Arial, sans-serif; color: #333;'>");
            htmlBody.append("<h2 style='color: #7c3aed;'>Restablecimiento de contraseña</h2>");
            htmlBody.append("<p>Has solicitado recuperar tu acceso a SpicyTechzz.</p>");
            htmlBody.append("<p>Tu nueva contraseña temporal es: <strong style='font-size: 1.2rem; color: #7c3aed;'>")
                    .append(nuevaPassword).append("</strong></p>");
            htmlBody.append("<p>Te recomendamos cambiarla desde tu perfil una vez que logres ingresar.</p>");
            htmlBody.append("<hr style='border: 0; border-top: 1px solid #eee; margin: 20px 0;'>");
            htmlBody.append(
                    "<p style='font-size: 0.8rem; color: #888;'>Si no solicitaste este cambio, puedes ignorar este correo.</p>");
            htmlBody.append("</div>");

            helper.setText(htmlBody.toString(), true);
            mailSender.send(mensaje);
        } catch (MessagingException e) {
            System.err.println("Error enviando correo de recuperación: " + e.getMessage());
        }
    }
}