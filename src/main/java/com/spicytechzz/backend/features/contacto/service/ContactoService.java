package com.spicytechzz.backend.features.contacto.service;

import com.spicytechzz.backend.features.auth.service.EmailService;
import com.spicytechzz.backend.features.contacto.dto.ContactoRequest;
import com.spicytechzz.backend.features.contacto.dto.ContactoResponse;
import com.spicytechzz.backend.features.contacto.dto.SeguimientoResponse;
import com.spicytechzz.backend.features.contacto.model.ContactoMensaje;
import com.spicytechzz.backend.features.contacto.model.EstadoContacto;
import com.spicytechzz.backend.features.contacto.repository.ContactoRepository;
import com.spicytechzz.backend.shared.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ContactoService {

    private final ContactoRepository contactoRepository;
    private final EmailService emailService;

    private static final java.util.Map<String, String> TIPO_LABELS = java.util.Map.of(
        "MANTENCION",   "Mantención",
        "CAMBIO_PIEZA", "Cambio de pieza",
        "FORMATEADO",   "Formateado",
        "DIAGNOSTICO",  "Diagnóstico",
        "OTRO",         "Otro"
    );

    @Transactional
    public ContactoResponse crear(ContactoRequest req) {
        int ticketNumero = (int) contactoRepository.countByEmailIgnoreCase(req.getEmail()) + 1;

        ContactoMensaje m = new ContactoMensaje();
        m.setNombre(req.getNombre());
        m.setEmail(req.getEmail());
        m.setTelefono(req.getTelefono());
        m.setTipoServicio(req.getTipoServicio());
        m.setMarcaModelo(req.getMarcaModelo());
        m.setDescripcion(req.getDescripcion());
        m.setTicketNumero(ticketNumero);
        ContactoMensaje guardado = contactoRepository.save(m);

        String numeroTicket = String.format("TKT-%04d", guardado.getTicketNumero());
        String tipoLabel = TIPO_LABELS.getOrDefault(req.getTipoServicio().name(), req.getTipoServicio().name());

        try {
            emailService.enviarConfirmacionContacto(req.getEmail(), req.getNombre(), numeroTicket, tipoLabel);
        } catch (Exception e) {
            System.err.println("Error enviando email de confirmación de contacto: " + e.getMessage());
        }

        return ContactoResponse.from(guardado);
    }

    public List<ContactoResponse> listarTodos() {
        return contactoRepository.findAllByOrderByFechaCreacionDesc().stream()
                .map(ContactoResponse::from)
                .collect(Collectors.toList());
    }

    public long contarNuevos() {
        return contactoRepository.countByEstado(EstadoContacto.NUEVO);
    }

    @Transactional
    public ContactoResponse marcarVisto(Long id) {
        ContactoMensaje m = contactoRepository.findById(id)
                .orElseThrow(() -> new ApiException("Mensaje no encontrado", HttpStatus.NOT_FOUND));
        if (m.getEstado() == EstadoContacto.NUEVO) {
            m.setEstado(EstadoContacto.VISTO);
            contactoRepository.save(m);
        }
        return ContactoResponse.from(m);
    }

    @Transactional
    public void eliminar(Long id) {
        if (!contactoRepository.existsById(id)) {
            throw new ApiException("Mensaje no encontrado", HttpStatus.NOT_FOUND);
        }
        contactoRepository.deleteById(id);
    }

    public SeguimientoResponse buscarSeguimiento(String ticket, String email) {
        int numero;
        try {
            String numStr = ticket.toUpperCase().replace("TKT-", "");
            numero = Integer.parseInt(numStr);
        } catch (NumberFormatException e) {
            throw new ApiException("Número de ticket inválido", HttpStatus.NOT_FOUND);
        }
        ContactoMensaje m = contactoRepository
                .findByEmailIgnoreCaseAndTicketNumero(email.trim(), numero)
                .orElseThrow(() -> new ApiException("Los datos no coinciden con ninguna solicitud", HttpStatus.NOT_FOUND));
        return SeguimientoResponse.from(m);
    }

    @Transactional
    public ContactoResponse responder(Long id, String textoRespuesta) {
        ContactoMensaje m = contactoRepository.findById(id)
                .orElseThrow(() -> new ApiException("Mensaje no encontrado", HttpStatus.NOT_FOUND));
        m.setEstado(EstadoContacto.RESPONDIDO);
        m.setRespuesta(textoRespuesta);
        ContactoMensaje guardado = contactoRepository.save(m);

        String numeroTicket = String.format("TKT-%04d", guardado.getTicketNumero());
        try {
            emailService.enviarRespuestaContacto(m.getEmail(), m.getNombre(), numeroTicket, textoRespuesta);
        } catch (Exception e) {
            System.err.println("Error enviando email de respuesta: " + e.getMessage());
        }

        return ContactoResponse.from(guardado);
    }
}
