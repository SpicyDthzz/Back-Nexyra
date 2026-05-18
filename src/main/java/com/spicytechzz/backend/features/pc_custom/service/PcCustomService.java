package com.spicytechzz.backend.features.pc_custom.service;

import com.spicytechzz.backend.features.pc_custom.dto.PcCustomRequest;
import com.spicytechzz.backend.features.pc_custom.dto.PcCustomResponse;
import com.spicytechzz.backend.features.pc_custom.model.PcCustomSolicitud;
import com.spicytechzz.backend.features.pc_custom.repository.PcCustomRepository;
import com.spicytechzz.backend.shared.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PcCustomService {

    private final PcCustomRepository pcCustomRepository;

    public List<PcCustomResponse> getAll() {
        return pcCustomRepository.findAllByOrderByFechaSolicitudDesc().stream()
                .map(PcCustomResponse::from)
                .toList();
    }

    public List<PcCustomResponse> getPendientes() {
        return pcCustomRepository.findByGestionadaFalse().stream()
                .map(PcCustomResponse::from)
                .toList();
    }

    public PcCustomResponse getById(Long id) {
        return PcCustomResponse.from(getSolicitud(id));
    }

    @Transactional
    public PcCustomResponse crear(PcCustomRequest request) {
        PcCustomSolicitud solicitud = new PcCustomSolicitud();
        solicitud.setRam(request.getRam());
        solicitud.setGpu(request.getGpu());
        solicitud.setPlacaMadre(request.getPlacaMadre());
        solicitud.setProcesador(request.getProcesador());
        solicitud.setAlmacenamiento(request.getAlmacenamiento());
        solicitud.setGabinete(request.getGabinete());
        solicitud.setFuentePoder(request.getFuentePoder());
        solicitud.setNombre(request.getNombre());
        solicitud.setEmail(request.getEmail());
        solicitud.setTelefono(request.getTelefono());
        solicitud.setNotasAdicionales(request.getNotasAdicionales());
        return PcCustomResponse.from(pcCustomRepository.save(solicitud));
    }

    @Transactional
    public PcCustomResponse marcarGestionada(Long id) {
        PcCustomSolicitud solicitud = getSolicitud(id);
        solicitud.setGestionada(true);
        return PcCustomResponse.from(pcCustomRepository.save(solicitud));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!pcCustomRepository.existsById(id)) {
            throw new ApiException("Solicitud no encontrada", HttpStatus.NOT_FOUND);
        }
        pcCustomRepository.deleteById(id);
    }

    private PcCustomSolicitud getSolicitud(Long id) {
        return pcCustomRepository.findById(id)
                .orElseThrow(() -> new ApiException("Solicitud no encontrada", HttpStatus.NOT_FOUND));
    }
}
