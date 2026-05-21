package com.spicytechzz.backend.features.equipment.service;

import com.spicytechzz.backend.features.auth.model.Usuario;
import com.spicytechzz.backend.features.auth.repository.UsuarioRepository;
import com.spicytechzz.backend.features.auth.service.EmailService;
import com.spicytechzz.backend.features.equipment.dto.EquipoRequest;
import com.spicytechzz.backend.features.equipment.dto.EquipoResponse;
import com.spicytechzz.backend.features.equipment.dto.IntervencionRequest;
import com.spicytechzz.backend.features.equipment.dto.IntervencionResponse;
import com.spicytechzz.backend.features.equipment.model.Equipo;
import com.spicytechzz.backend.features.equipment.model.Intervencion;
import com.spicytechzz.backend.features.equipment.repository.EquipoRepository;
import com.spicytechzz.backend.features.equipment.repository.IntervencionRepository;
import com.spicytechzz.backend.shared.enums.EstadoEquipoTaller;
import com.spicytechzz.backend.shared.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EquipoService {

    private final EquipoRepository equipoRepository;
    private final IntervencionRepository intervencionRepository;
    private final UsuarioRepository usuarioRepository;
    private final EmailService emailService;

    public List<EquipoResponse> getAll() {
        return equipoRepository.findAll().stream()
                .map(EquipoResponse::fromEquipo)
                .toList();
    }

    public EquipoResponse getByCodigoUnico(String codigo) {
        Equipo equipo = equipoRepository.findByCodigoUnico(codigo)
                .orElseThrow(() -> new ApiException("Equipo no encontrado con código: " + codigo, HttpStatus.NOT_FOUND));
        List<Intervencion> historial = intervencionRepository.findByEquipoIdOrderByFechaDesc(equipo.getId());
        return EquipoResponse.fromEquipoWithHistorial(equipo, historial);
    }

    public List<EquipoResponse> getByUsuarioEmail(String email) {
        return equipoRepository.findByUsuarioEmail(email).stream()
                .map(EquipoResponse::fromEquipo)
                .toList();
    }

    public List<EquipoResponse> getByUsuarioId(Long usuarioId) {
        return equipoRepository.findByUsuarioId(usuarioId).stream()
                .map(EquipoResponse::fromEquipo)
                .toList();
    }

    @Transactional
    public EquipoResponse create(EquipoRequest request) {
        Equipo equipo = new Equipo();
        equipo.setCodigoUnico(generarCodigoUnico());
        mapRequestToEquipo(request, equipo);
        return EquipoResponse.fromEquipo(equipoRepository.save(equipo));
    }

    @Transactional
    public EquipoResponse update(Long id, EquipoRequest request) {
        Equipo equipo = getEquipo(id);
        mapRequestToEquipo(request, equipo);
        return EquipoResponse.fromEquipo(equipoRepository.save(equipo));
    }

    @Transactional
    public EquipoResponse updateEstado(Long id, String estado) {
        Equipo equipo = getEquipo(id);
        try {
            equipo.setEstado(EstadoEquipoTaller.valueOf(estado));
        } catch (IllegalArgumentException e) {
            throw new ApiException("Estado inválido: " + estado);
        }
        EquipoResponse response = EquipoResponse.fromEquipo(equipoRepository.save(equipo));
        if (!estado.equals("RECIBIDO")) {
            try {
                String emailCliente = equipo.getUsuario() != null
                        ? equipo.getUsuario().getEmail() : equipo.getClienteEmailManual();
                String nombreCliente = equipo.getUsuario() != null
                        ? equipo.getUsuario().getNombre() : equipo.getClienteNombreManual();
                String marcaModelo = ((equipo.getMarca() != null ? equipo.getMarca() : "")
                        + " " + (equipo.getModelo() != null ? equipo.getModelo() : "")).trim();
                if (emailCliente != null && !emailCliente.isBlank()) {
                    emailService.enviarCambioEstadoEquipo(emailCliente, nombreCliente, marcaModelo, estado);
                }
            } catch (Exception e) {
                System.err.println("Error enviando email de estado de equipo: " + e.getMessage());
            }
        }
        return response;
    }

    @Transactional
    public void delete(Long id) {
        if (!equipoRepository.existsById(id)) {
            throw new ApiException("Equipo no encontrado", HttpStatus.NOT_FOUND);
        }
        equipoRepository.deleteById(id);
    }

    public List<IntervencionResponse> getIntervenciones(Long equipoId) {
        getEquipo(equipoId);
        return intervencionRepository.findByEquipoIdOrderByFechaDesc(equipoId).stream()
                .map(IntervencionResponse::from)
                .toList();
    }

    @Transactional
    public IntervencionResponse addIntervencion(Long equipoId, IntervencionRequest request) {
        Equipo equipo = getEquipo(equipoId);
        Intervencion intervencion = new Intervencion();
        intervencion.setEquipo(equipo);
        mapRequestToIntervencion(request, intervencion);
        IntervencionResponse response = IntervencionResponse.from(intervencionRepository.save(intervencion));
        try {
            String emailCliente = equipo.getUsuario() != null
                    ? equipo.getUsuario().getEmail() : equipo.getClienteEmailManual();
            String nombreCliente = equipo.getUsuario() != null
                    ? equipo.getUsuario().getNombre() : equipo.getClienteNombreManual();
            String marcaModelo = ((equipo.getMarca() != null ? equipo.getMarca() : "")
                    + " " + (equipo.getModelo() != null ? equipo.getModelo() : "")).trim();
            if (emailCliente != null && !emailCliente.isBlank()) {
                emailService.enviarNuevaIntervencion(emailCliente, nombreCliente, marcaModelo,
                        intervencion.getProblemaReportado(), intervencion.getTecnicoResponsable(),
                        intervencion.getPrecio());
            }
        } catch (Exception e) {
            System.err.println("Error enviando email de intervención: " + e.getMessage());
        }
        return response;
    }

    @Transactional
    public IntervencionResponse updateIntervencion(Long intervencionId, IntervencionRequest request) {
        Intervencion intervencion = intervencionRepository.findById(intervencionId)
                .orElseThrow(() -> new ApiException("Intervención no encontrada", HttpStatus.NOT_FOUND));
        mapRequestToIntervencion(request, intervencion);
        return IntervencionResponse.from(intervencionRepository.save(intervencion));
    }

    @Transactional
    public void deleteIntervencion(Long intervencionId) {
        if (!intervencionRepository.existsById(intervencionId)) {
            throw new ApiException("Intervención no encontrada", HttpStatus.NOT_FOUND);
        }
        intervencionRepository.deleteById(intervencionId);
    }

    private String generarCodigoUnico() {
        int year = LocalDateTime.now().getYear();
        long count = equipoRepository.count() + 1;
        String codigo = String.format("ST-%d-%04d", year, count);
        while (equipoRepository.findByCodigoUnico(codigo).isPresent()) {
            count++;
            codigo = String.format("ST-%d-%04d", year, count);
        }
        return codigo;
    }

    private void mapRequestToEquipo(EquipoRequest request, Equipo equipo) {
        if (request.getNombreEquipo() != null) equipo.setNombreEquipo(request.getNombreEquipo());
        if (request.getDescripcionServicio() != null) equipo.setDescripcionServicio(request.getDescripcionServicio());
        if (request.getPrecioFinal() != null) equipo.setPrecioFinal(request.getPrecioFinal());
        if (request.getTipo() != null) equipo.setTipo(request.getTipo());
        if (request.getMarca() != null) equipo.setMarca(request.getMarca());
        if (request.getModelo() != null) equipo.setModelo(request.getModelo());
        if (request.getSerie() != null) equipo.setSerie(request.getSerie());
        if (request.getEspecificaciones() != null) equipo.setEspecificaciones(request.getEspecificaciones());
        if (request.getObservaciones() != null) equipo.setObservaciones(request.getObservaciones());
        if (request.getClienteNombreManual() != null) equipo.setClienteNombreManual(request.getClienteNombreManual());
        if (request.getClienteEmailManual() != null) equipo.setClienteEmailManual(request.getClienteEmailManual());
        if (request.getClienteTelefonoManual() != null) equipo.setClienteTelefonoManual(request.getClienteTelefonoManual());
        if (request.getUsuarioId() != null) {
            Usuario usuario = usuarioRepository.findById(request.getUsuarioId())
                    .orElseThrow(() -> new ApiException("Usuario no encontrado", HttpStatus.NOT_FOUND));
            equipo.setUsuario(usuario);
        }
    }

    private void mapRequestToIntervencion(IntervencionRequest request, Intervencion intervencion) {
        if (request.getProblemaReportado() != null) intervencion.setProblemaReportado(request.getProblemaReportado());
        if (request.getDiagnostico() != null) intervencion.setDiagnostico(request.getDiagnostico());
        if (request.getSolucionAplicada() != null) intervencion.setSolucionAplicada(request.getSolucionAplicada());
        if (request.getPrecio() != null) intervencion.setPrecio(request.getPrecio());
        if (request.getGarantiaHasta() != null) intervencion.setGarantiaHasta(request.getGarantiaHasta());
        if (request.getTecnicoResponsable() != null) intervencion.setTecnicoResponsable(request.getTecnicoResponsable());
    }

    private Equipo getEquipo(Long id) {
        return equipoRepository.findById(id)
                .orElseThrow(() -> new ApiException("Equipo no encontrado", HttpStatus.NOT_FOUND));
    }
}
