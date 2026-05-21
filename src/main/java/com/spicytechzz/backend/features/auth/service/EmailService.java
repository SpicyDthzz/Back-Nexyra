package com.spicytechzz.backend.features.auth.service;

import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.events.PdfDocumentEvent;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfPage;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.canvas.PdfCanvas;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${mail.from}")
    private String from;

    public void enviarEmail(String para, String asunto, String htmlContent) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(from);
            helper.setTo(para);
            helper.setSubject(asunto);
            helper.setText(htmlContent, true);
            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("=== ERROR ENVIANDO EMAIL ===");
            System.err.println("Para: " + para);
            System.err.println("Asunto: " + asunto);
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void enviarEmailConAdjunto(String para, String asunto, String htmlContent,
                                      byte[] adjunto, String nombreAdjunto) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(from);
            helper.setTo(para);
            helper.setSubject(asunto);
            helper.setText(htmlContent, true);
            helper.addAttachment(nombreAdjunto, new ByteArrayResource(adjunto));
            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("Error enviando email con adjunto: " + e.getMessage());
        }
    }

    public void enviarBienvenida(String email, String nombre) {
        String html = """
            <html><body style='background:#0c0c0e;font-family:sans-serif;color:#fff;padding:20px'>
            <div style='max-width:600px;margin:0 auto;background:#161618;border:1px solid #2d2d2d;border-radius:12px;overflow:hidden'>
              <div style='background:#1a1a1c;padding:30px;text-align:center;border-bottom:2px solid #a855f7'>
                <h1 style='margin:0;font-size:28px'>Spicy<span style='color:#a855f7'>Techzz</span></h1>
              </div>
              <div style='padding:30px'>
                <h2>¡Bienvenido/a, %s!</h2>
                <p style='color:#94a3b8'>Tu cuenta ha sido creada exitosamente. Ya puedes explorar nuestro catálogo de hardware y acceder a todos nuestros servicios.</p>
                <p style='font-size:11px;color:#64748b;margin-top:30px'>Soporte técnico especializado — Santiago, Chile.</p>
              </div>
            </div>
            </body></html>""".formatted(nombre);

        enviarEmail(email, "Bienvenido/a a SpicyTechzz", html);
    }

    public void enviarPasswordTemporal(String email, String nombre, String password) {
        String html = """
            <html><body style='background:#0c0c0e;font-family:sans-serif;color:#fff;padding:20px'>
            <div style='max-width:600px;margin:0 auto;background:#161618;border:1px solid #2d2d2d;border-radius:12px;overflow:hidden'>
              <div style='background:#1a1a1c;padding:30px;text-align:center;border-bottom:2px solid #a855f7'>
                <h1 style='margin:0;font-size:28px'>Spicy<span style='color:#a855f7'>Techzz</span></h1>
              </div>
              <div style='padding:30px'>
                <h2>Recuperación de contraseña</h2>
                <p style='color:#94a3b8'>Hola %s, tu contraseña temporal es:</p>
                <div style='background:#0c0c0e;padding:15px;border-radius:8px;text-align:center;border:1px solid #a855f7;font-size:20px;font-weight:bold;letter-spacing:3px'>%s</div>
                <p style='color:#94a3b8;margin-top:20px'>Por favor inicia sesión y cámbiala inmediatamente.</p>
              </div>
            </div>
            </body></html>""".formatted(nombre, password);

        enviarEmail(email, "Recuperación de contraseña — SpicyTechzz", html);
    }

    public void enviarConfirmacionPedido(String para, String nombreCliente, Long pedidoId,
                                          List<String[]> items, BigDecimal total) {
        byte[] pdf = generarBoletaPdf(pedidoId, nombreCliente, items, total);

        String html = """
            <html><body style='background:#0c0c0e;font-family:sans-serif;color:#fff;padding:20px'>
            <div style='max-width:600px;margin:0 auto;background:#161618;border:1px solid #2d2d2d;border-radius:12px;overflow:hidden'>
              <div style='background:#1a1a1c;padding:30px;text-align:center;border-bottom:2px solid #a855f7'>
                <h1 style='margin:0;font-size:28px'>Spicy<span style='color:#a855f7'>Techzz</span></h1>
              </div>
              <div style='padding:30px'>
                <h2 style='margin-top:0'>¡Gracias por tu compra, %s!</h2>
                <p style='color:#94a3b8'>Tu pedido <strong style='color:#a855f7'>#%d</strong> ha sido confirmado exitosamente.</p>
                <div style='background:#0c0c0e;border:1px solid #2d2d2d;border-radius:8px;padding:16px;margin:20px 0'>
                  <p style='margin:0 0 6px;color:#64748b;font-size:12px'>TOTAL PAGADO</p>
                  <p style='margin:0;font-size:24px;font-weight:bold;color:#a855f7'>%s</p>
                </div>
                <p style='color:#94a3b8'>Adjuntamos tu boleta en PDF con el detalle completo de tu compra.</p>
                <p style='color:#94a3b8'>Puedes revisar el estado de tu envío en la sección <strong>Mis Pedidos</strong>.</p>
                <p style='font-size:11px;color:#64748b;margin-top:30px'>SpicyTechzz — Soporte técnico especializado | Santiago, Chile</p>
              </div>
            </div>
            </body></html>""".formatted(nombreCliente, pedidoId, formatCLP(total));

        enviarEmailConAdjunto(para, "Confirmación de compra #" + pedidoId + " — SpicyTechzz",
            html, pdf, "boleta-" + pedidoId + ".pdf");
    }

    public void enviarRestockDisponible(String para, String nombreProducto, java.math.BigDecimal precio) {
        String html = """
            <html><body style='background:#0c0c0e;font-family:sans-serif;color:#fff;padding:20px'>
            <div style='max-width:600px;margin:0 auto;background:#161618;border:1px solid #2d2d2d;border-radius:12px;overflow:hidden'>
              <div style='background:#1a1a1c;padding:30px;text-align:center;border-bottom:2px solid #a855f7'>
                <h1 style='margin:0;font-size:28px'>Spicy<span style='color:#a855f7'>Techzz</span></h1>
              </div>
              <div style='padding:30px'>
                <h2 style='margin-top:0'>¡Ya está disponible!</h2>
                <p style='color:#94a3b8'>El producto que estabas esperando volvió al stock:</p>
                <div style='background:#0c0c0e;border:1px solid #a855f7;border-radius:10px;padding:20px;margin:20px 0'>
                  <p style='margin:0 0 8px;font-size:1.1rem;font-weight:700;color:#fff'>%s</p>
                  <p style='margin:0;font-size:1.4rem;font-weight:800;color:#a855f7'>%s</p>
                </div>
                <p style='color:#94a3b8'>Date prisa, el stock puede agotarse pronto.</p>
                <p style='font-size:11px;color:#64748b;margin-top:30px'>SpicyTechzz — Soporte técnico especializado | Santiago, Chile</p>
              </div>
            </div>
            </body></html>""".formatted(nombreProducto, formatCLP(precio));

        enviarEmail(para, "¡" + nombreProducto + " volvió al stock! — SpicyTechzz", html);
    }

    public void enviarCambioEstadoPedido(String para, String nombre, Long numeroPedido, String estado) {
        record Cfg(String asunto, String color, String titulo, String mensaje) {}
        Cfg cfg = switch (estado) {
            case "CONFIRMADO" -> new Cfg("✅ Pedido confirmado",  "#22c55e",
                    "¡Tu pedido fue confirmado!",
                    "Estamos preparando todo para enviártelo pronto. Te notificaremos cuando esté en camino.");
            case "EN_PROCESO" -> new Cfg("🔧 Pedido en preparación", "#f59e0b",
                    "Tu pedido está en preparación",
                    "Nuestro equipo está armando tu pedido con cuidado.");
            case "ENVIADO"    -> new Cfg("📦 Pedido enviado", "#3b82f6",
                    "¡Tu pedido está en camino!",
                    "Tu pedido ya fue despachado y pronto llegará a tu dirección.");
            case "ENTREGADO"  -> new Cfg("🎉 Pedido entregado", "#a855f7",
                    "¡Pedido entregado!",
                    "Esperamos que disfrutes tu compra. Si tienes alguna consulta, contáctanos.");
            default           -> new Cfg("Actualización de pedido", "#a855f7",
                    "Actualización de tu pedido",
                    "El estado de tu pedido ha sido actualizado.");
        };
        String html = """
            <html><body style='background:#0c0c0e;font-family:sans-serif;color:#fff;padding:20px'>
            <div style='max-width:600px;margin:0 auto;background:#161618;border:1px solid #2d2d2d;border-radius:12px;overflow:hidden'>
              <div style='background:#1a1a1c;padding:30px;text-align:center;border-bottom:2px solid %s'>
                <h1 style='margin:0;font-size:28px'>Spicy<span style='color:#a855f7'>Techzz</span></h1>
              </div>
              <div style='padding:30px'>
                <h2 style='margin-top:0'>%s</h2>
                <p style='color:#94a3b8'>Hola <strong>%s</strong>, tu pedido <strong style='color:#a855f7'>#%d</strong> ha sido actualizado.</p>
                <div style='background:#0c0c0e;border-left:3px solid %s;border-radius:6px;padding:20px;margin:20px 0'>
                  <p style='margin:0;color:#e2e8f0;line-height:1.7'>%s</p>
                </div>
                <p style='color:#94a3b8'>Puedes revisar el estado completo en <strong>Mis Pedidos</strong>.</p>
                <p style='font-size:11px;color:#64748b;margin-top:30px'>SpicyTechzz — Soporte técnico especializado | Santiago, Chile</p>
              </div>
            </div>
            </body></html>""".formatted(cfg.color(), cfg.titulo(), nombre, numeroPedido, cfg.color(), cfg.mensaje());
        enviarEmail(para, cfg.asunto() + " #" + numeroPedido + " — SpicyTechzz", html);
    }

    public void enviarNuevaIntervencion(String para, String nombre, String marcaModelo,
                                         String problema, String tecnico, BigDecimal precio) {
        String tecnicoFinal = (tecnico != null && !tecnico.isBlank()) ? tecnico : "Equipo SpicyTechzz";
        String html = """
            <html><body style='background:#0c0c0e;font-family:sans-serif;color:#fff;padding:20px'>
            <div style='max-width:600px;margin:0 auto;background:#161618;border:1px solid #2d2d2d;border-radius:12px;overflow:hidden'>
              <div style='background:#1a1a1c;padding:30px;text-align:center;border-bottom:2px solid #a855f7'>
                <h1 style='margin:0;font-size:28px'>Spicy<span style='color:#a855f7'>Techzz</span></h1>
              </div>
              <div style='padding:30px'>
                <h2 style='margin-top:0'>🔧 Nueva intervención en tu equipo</h2>
                <p style='color:#94a3b8'>Hola <strong>%s</strong>, se registró una intervención técnica en tu equipo <strong>%s</strong>.</p>
                <div style='background:#0c0c0e;border:1px solid #2d2d2d;border-radius:8px;padding:16px;margin:20px 0'>
                  <p style='margin:0 0 4px;color:#64748b;font-size:11px;text-transform:uppercase;letter-spacing:.06em'>PROBLEMA REPORTADO</p>
                  <p style='margin:0 0 14px;color:#e2e8f0'>%s</p>
                  <p style='margin:0 0 4px;color:#64748b;font-size:11px;text-transform:uppercase;letter-spacing:.06em'>TÉCNICO RESPONSABLE</p>
                  <p style='margin:0 0 14px;color:#e2e8f0'>%s</p>
                  <p style='margin:0 0 4px;color:#64748b;font-size:11px;text-transform:uppercase;letter-spacing:.06em'>COSTO</p>
                  <p style='margin:0;font-size:1.3rem;font-weight:bold;color:#a855f7'>%s</p>
                </div>
                <p style='color:#94a3b8'>Puedes ver el detalle completo en <strong>Mis Equipos</strong>.</p>
                <p style='font-size:11px;color:#64748b;margin-top:30px'>SpicyTechzz — Soporte técnico especializado | Santiago, Chile</p>
              </div>
            </div>
            </body></html>""".formatted(nombre, marcaModelo, problema, tecnicoFinal, formatCLP(precio));
        enviarEmail(para, "🔧 Nueva intervención en tu " + marcaModelo + " — SpicyTechzz", html);
    }

    public void enviarCambioEstadoEquipo(String para, String nombre, String marcaModelo, String estado) {
        record Cfg(String emoji, String color, String label, String mensaje) {}
        Cfg cfg = switch (estado) {
            case "EN_DIAGNOSTICO" -> new Cfg("🔍", "#f59e0b", "En diagnóstico",
                    "Tu equipo está siendo diagnosticado. Te informaremos pronto sobre los hallazgos.");
            case "EN_REPARACION"  -> new Cfg("🔧", "#3b82f6", "En reparación",
                    "Tu equipo está siendo reparado por nuestros técnicos.");
            case "LISTO"          -> new Cfg("✅", "#22c55e", "Listo para retirar",
                    "¡Tu equipo ya está listo! Puedes pasar a buscarlo por el taller.");
            case "ENTREGADO"      -> new Cfg("🎉", "#a855f7", "Entregado",
                    "Tu equipo fue entregado. Esperamos que todo esté en perfecto orden.");
            default               -> new Cfg("📋", "#a855f7", estado,
                    "El estado de tu equipo en el taller ha sido actualizado.");
        };
        String html = """
            <html><body style='background:#0c0c0e;font-family:sans-serif;color:#fff;padding:20px'>
            <div style='max-width:600px;margin:0 auto;background:#161618;border:1px solid #2d2d2d;border-radius:12px;overflow:hidden'>
              <div style='background:#1a1a1c;padding:30px;text-align:center;border-bottom:2px solid %s'>
                <h1 style='margin:0;font-size:28px'>Spicy<span style='color:#a855f7'>Techzz</span></h1>
              </div>
              <div style='padding:30px'>
                <h2 style='margin-top:0'>%s Actualización de tu equipo</h2>
                <p style='color:#94a3b8'>Hola <strong>%s</strong>, hay una novedad sobre tu <strong>%s</strong>:</p>
                <div style='background:#0c0c0e;border-left:3px solid %s;border-radius:6px;padding:20px;margin:20px 0'>
                  <p style='margin:0 0 6px;color:#64748b;font-size:11px;text-transform:uppercase;letter-spacing:.06em'>ESTADO ACTUAL</p>
                  <p style='margin:0 0 10px;font-size:1.1rem;font-weight:700;color:#fff'>%s</p>
                  <p style='margin:0;color:#94a3b8;line-height:1.6'>%s</p>
                </div>
                <p style='color:#94a3b8'>Puedes ver el historial completo en <strong>Mis Equipos</strong>.</p>
                <p style='font-size:11px;color:#64748b;margin-top:30px'>SpicyTechzz — Soporte técnico especializado | Santiago, Chile</p>
              </div>
            </div>
            </body></html>""".formatted(cfg.color(), cfg.emoji(), nombre, marcaModelo, cfg.color(), cfg.label(), cfg.mensaje());
        enviarEmail(para, cfg.emoji() + " Tu " + marcaModelo + ": " + cfg.label() + " — SpicyTechzz", html);
    }

    public void enviarCancelacionPedido(String para, String nombreCliente, Long pedidoId) {
        String html = """
            <html><body style='background:#0c0c0e;font-family:sans-serif;color:#fff;padding:20px'>
            <div style='max-width:600px;margin:0 auto;background:#161618;border:1px solid #2d2d2d;border-radius:12px'>
              <div style='background:#1a1a1c;padding:30px;text-align:center;border-bottom:2px solid #ef4444'>
                <h1 style='margin:0;font-size:28px'>Spicy<span style='color:#a855f7'>Techzz</span></h1>
              </div>
              <div style='padding:30px'>
                <h2>Pedido #%d cancelado</h2>
                <p style='color:#94a3b8'>Hola %s, lamentamos informarte que tu pedido <strong>#%d</strong> ha sido cancelado por nuestro equipo.</p>
                <p style='color:#94a3b8'>Si tienes dudas, contáctanos por WhatsApp o email.</p>
              </div>
            </div>
            </body></html>""".formatted(pedidoId, nombreCliente, pedidoId);

        enviarEmail(para, "Tu pedido #" + pedidoId + " fue cancelado — SpicyTechzz", html);
    }

    private byte[] generarBoletaPdf(Long pedidoId, String cliente, List<String[]> items, BigDecimal total) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            DeviceRgb cBg    = new DeviceRgb(13, 13, 15);
            DeviceRgb cCard  = new DeviceRgb(22, 22, 24);
            DeviceRgb cRow   = new DeviceRgb(18, 18, 20);
            DeviceRgb cPurp  = new DeviceRgb(124, 58, 237);
            DeviceRgb cPurpL = new DeviceRgb(168, 85, 247);
            DeviceRgb cWhite = new DeviceRgb(255, 255, 255);
            DeviceRgb cGray  = new DeviceRgb(148, 163, 184);
            DeviceRgb cGrayD = new DeviceRgb(100, 116, 139);
            DeviceRgb cGreen = new DeviceRgb(34, 197, 94);
            DeviceRgb cBord  = new DeviceRgb(45, 45, 45);
            DeviceRgb cTot   = new DeviceRgb(60, 20, 120);

            PdfFont bold    = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
            PdfFont regular = PdfFontFactory.createFont(StandardFonts.HELVETICA);

            PdfWriter writer = new PdfWriter(out);
            PdfDocument pdfDoc = new PdfDocument(writer);

            pdfDoc.addEventHandler(PdfDocumentEvent.START_PAGE, evt -> {
                PdfDocumentEvent e = (PdfDocumentEvent) evt;
                PdfPage page = e.getPage();
                PdfCanvas canvas = new PdfCanvas(
                    page.newContentStreamBefore(), page.getResources(), e.getDocument());
                float w = page.getPageSize().getWidth();
                float h = page.getPageSize().getHeight();
                canvas.setFillColor(cBg).rectangle(0, 0, w, h).fill().release();
            });

            Document doc = new Document(pdfDoc, PageSize.A4);
            doc.setMargins(0, 0, 40, 0);
            float M = 40f;

            // ── CABECERA PÚRPURA ──
            Table header = new Table(UnitValue.createPercentArray(new float[]{1})).useAllAvailableWidth();
            Cell hCell = new Cell().setBackgroundColor(cPurp).setBorder(Border.NO_BORDER).setPadding(28);
            hCell.add(new Paragraph("SpicyTechzz")
                .setFont(bold).setFontSize(30).setFontColor(cWhite)
                .setTextAlignment(TextAlignment.CENTER).setMarginBottom(4));
            hCell.add(new Paragraph("Boleta de Compra")
                .setFont(regular).setFontSize(11)
                .setFontColor(new DeviceRgb(220, 200, 255))
                .setTextAlignment(TextAlignment.CENTER));
            header.addCell(hCell);
            doc.add(header);

            Table accent = new Table(UnitValue.createPercentArray(new float[]{1})).useAllAvailableWidth();
            accent.addCell(new Cell().setHeight(4).setBackgroundColor(cPurpL).setBorder(Border.NO_BORDER));
            doc.add(accent);

            // ── SECCIÓN INFO ──
            doc.add(new Paragraph(" ").setFontSize(6));

            Table info = new Table(UnitValue.createPercentArray(new float[]{1, 1}))
                .useAllAvailableWidth().setMarginLeft(M).setMarginRight(M);

            Cell iLeft = new Cell().setBackgroundColor(cCard).setBorder(new SolidBorder(cBord, 1)).setPadding(14);
            iLeft.add(new Paragraph("PEDIDO").setFont(regular).setFontSize(8).setFontColor(cGray));
            iLeft.add(new Paragraph("#" + pedidoId).setFont(bold).setFontSize(22).setFontColor(cPurpL).setMarginBottom(6));
            iLeft.add(new Paragraph("CLIENTE").setFont(regular).setFontSize(8).setFontColor(cGray));
            iLeft.add(new Paragraph(cliente).setFont(bold).setFontSize(12).setFontColor(cWhite));
            info.addCell(iLeft);

            Cell iRight = new Cell().setBackgroundColor(cCard).setBorder(new SolidBorder(cBord, 1))
                .setPadding(14).setTextAlignment(TextAlignment.RIGHT);
            iRight.add(new Paragraph("FECHA").setFont(regular).setFontSize(8).setFontColor(cGray));
            iRight.add(new Paragraph(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")))
                .setFont(bold).setFontSize(12).setFontColor(cWhite).setMarginBottom(6));
            iRight.add(new Paragraph("ESTADO").setFont(regular).setFontSize(8).setFontColor(cGray));
            iRight.add(new Paragraph("PAGADO").setFont(bold).setFontSize(13).setFontColor(cGreen));
            info.addCell(iRight);
            doc.add(info);

            doc.add(new Paragraph(" ").setFontSize(6));

            // ── TABLA DE PRODUCTOS ──
            Table tabla = new Table(UnitValue.createPercentArray(new float[]{3, 1}))
                .useAllAvailableWidth().setMarginLeft(M).setMarginRight(M);

            tabla.addHeaderCell(new Cell().setBackgroundColor(cPurp).setBorder(Border.NO_BORDER).setPadding(10)
                .add(new Paragraph("PRODUCTO").setFont(bold).setFontSize(10).setFontColor(cWhite)));
            tabla.addHeaderCell(new Cell().setBackgroundColor(cPurp).setBorder(Border.NO_BORDER)
                .setPadding(10).setTextAlignment(TextAlignment.RIGHT)
                .add(new Paragraph("SUBTOTAL").setFont(bold).setFontSize(10).setFontColor(cWhite)));

            for (int i = 0; i < items.size(); i++) {
                DeviceRgb rowBg = (i % 2 == 0) ? cCard : cRow;
                SolidBorder rowBord = new SolidBorder(cBord, 0.5f);
                tabla.addCell(new Cell().setBackgroundColor(rowBg).setBorder(rowBord).setPadding(10)
                    .add(new Paragraph(items.get(i)[0]).setFont(regular).setFontSize(10).setFontColor(cWhite)));
                tabla.addCell(new Cell().setBackgroundColor(rowBg).setBorder(rowBord)
                    .setPadding(10).setTextAlignment(TextAlignment.RIGHT)
                    .add(new Paragraph(items.get(i)[1]).setFont(bold).setFontSize(10).setFontColor(cWhite)));
            }
            doc.add(tabla);

            // ── FILA TOTAL ──
            Table totRow = new Table(UnitValue.createPercentArray(new float[]{3, 1}))
                .useAllAvailableWidth().setMarginLeft(M).setMarginRight(M);
            totRow.addCell(new Cell().setBackgroundColor(cTot).setBorder(Border.NO_BORDER).setPadding(12)
                .add(new Paragraph("TOTAL A PAGAR").setFont(bold).setFontSize(11).setFontColor(cGray)));
            totRow.addCell(new Cell().setBackgroundColor(cTot).setBorder(Border.NO_BORDER)
                .setPadding(12).setTextAlignment(TextAlignment.RIGHT)
                .add(new Paragraph(formatCLP(total)).setFont(bold).setFontSize(15).setFontColor(cPurpL)));
            doc.add(totRow);

            // ── PIE DE PÁGINA ──
            doc.add(new Paragraph(" ").setFontSize(20));
            doc.add(new Paragraph("SpicyTechzz  —  Soporte tecnico especializado  |  Santiago, Chile")
                .setFont(regular).setFontSize(8).setFontColor(cGrayD)
                .setTextAlignment(TextAlignment.CENTER));

            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            System.err.println("Error generando PDF: " + e.getMessage());
            return new byte[0];
        }
    }

    public void enviarConfirmacionContacto(String para, String nombre, String numeroTicket, String tipoServicio) {
        String html = """
            <html><body style='background:#0c0c0e;font-family:sans-serif;color:#fff;padding:20px'>
            <div style='max-width:600px;margin:0 auto;background:#161618;border:1px solid #2d2d2d;border-radius:12px;overflow:hidden'>
              <div style='background:#1a1a1c;padding:30px;text-align:center;border-bottom:2px solid #a855f7'>
                <h1 style='margin:0;font-size:28px'>Spicy<span style='color:#a855f7'>Techzz</span></h1>
              </div>
              <div style='padding:30px'>
                <h2 style='margin-top:0'>¡Recibimos tu solicitud, %s!</h2>
                <p style='color:#94a3b8'>Tu mensaje fue recibido correctamente. Nuestro equipo lo revisará y te contactará a la brevedad.</p>
                <div style='background:#0c0c0e;border:1px solid #a855f7;border-radius:10px;padding:20px;margin:20px 0'>
                  <p style='margin:0 0 6px;color:#64748b;font-size:12px'>NÚMERO DE TICKET</p>
                  <p style='margin:0 0 14px;font-size:22px;font-weight:bold;color:#a855f7'>%s</p>
                  <p style='margin:0 0 4px;color:#64748b;font-size:12px'>TIPO DE SERVICIO</p>
                  <p style='margin:0;font-size:14px;color:#e2e8f0'>%s</p>
                </div>
                <p style='color:#94a3b8'>Guarda este número de ticket para hacer seguimiento de tu solicitud.</p>
                <p style='font-size:11px;color:#64748b;margin-top:30px'>SpicyTechzz — Soporte técnico especializado | Santiago, Chile</p>
              </div>
            </div>
            </body></html>""".formatted(nombre, numeroTicket, tipoServicio);

        enviarEmail(para, "Solicitud recibida " + numeroTicket + " — SpicyTechzz", html);
    }

    public void enviarRespuestaContacto(String para, String nombre, String numeroTicket, String respuesta) {
        String html = """
            <html><body style='background:#0c0c0e;font-family:sans-serif;color:#fff;padding:20px'>
            <div style='max-width:600px;margin:0 auto;background:#161618;border:1px solid #2d2d2d;border-radius:12px;overflow:hidden'>
              <div style='background:#1a1a1c;padding:30px;text-align:center;border-bottom:2px solid #a855f7'>
                <h1 style='margin:0;font-size:28px'>Spicy<span style='color:#a855f7'>Techzz</span></h1>
              </div>
              <div style='padding:30px'>
                <h2 style='margin-top:0'>Respuesta a tu solicitud %s</h2>
                <p style='color:#94a3b8'>Hola <strong>%s</strong>, nuestro equipo ha revisado tu solicitud y te enviamos la siguiente respuesta:</p>
                <div style='background:#0c0c0e;border-left:3px solid #a855f7;border-radius:6px;padding:20px;margin:20px 0;white-space:pre-wrap'>
                  <p style='margin:0;color:#e2e8f0;line-height:1.7;font-size:14px'>%s</p>
                </div>
                <p style='color:#94a3b8'>Si tienes más preguntas, no dudes en contactarnos de nuevo.</p>
                <p style='font-size:11px;color:#64748b;margin-top:30px'>SpicyTechzz — Soporte técnico especializado | Santiago, Chile</p>
              </div>
            </div>
            </body></html>""".formatted(numeroTicket, nombre, respuesta);

        enviarEmail(para, "Respuesta a tu solicitud " + numeroTicket + " — SpicyTechzz", html);
    }

    private String formatCLP(BigDecimal monto) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator('.');
        return new DecimalFormat("$#,###", symbols).format(monto);
    }
}
