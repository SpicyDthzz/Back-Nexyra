package com.spicytechzz.backend.features.address.service;

import com.spicytechzz.backend.features.address.dto.DireccionRequest;
import com.spicytechzz.backend.features.address.dto.DireccionResponse;
import com.spicytechzz.backend.features.address.model.Direccion;
import com.spicytechzz.backend.features.address.repository.DireccionRepository;
import com.spicytechzz.backend.features.auth.model.Usuario;
import com.spicytechzz.backend.features.auth.repository.UsuarioRepository;
import com.spicytechzz.backend.shared.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DireccionService {

    private final DireccionRepository direccionRepository;
    private final UsuarioRepository usuarioRepository;

    private Usuario getUsuario(String email) {
        return usuarioRepository.findByEmail(email)
            .orElseThrow(() -> new ApiException("Usuario no encontrado", HttpStatus.NOT_FOUND));
    }

    public List<DireccionResponse> listar(String email) {
        Usuario usuario = getUsuario(email);
        return direccionRepository
            .findByUsuarioOrderByEsPrincipalDescFechaCreacionAsc(usuario)
            .stream()
            .map(DireccionResponse::from)
            .collect(Collectors.toList());
    }

    @Transactional
    public DireccionResponse crear(String email, DireccionRequest req) {
        Usuario usuario = getUsuario(email);
        boolean esPrimera = direccionRepository
            .findByUsuarioOrderByEsPrincipalDescFechaCreacionAsc(usuario).isEmpty();

        Direccion d = new Direccion();
        d.setUsuario(usuario);
        d.setAlias(req.getAlias());
        d.setCalle(req.getCalle());
        d.setCiudad(req.getCiudad());
        d.setRegion(req.getRegion());
        d.setCodigoPostal(req.getCodigoPostal());
        d.setEsPrincipal(esPrimera);

        return DireccionResponse.from(direccionRepository.save(d));
    }

    @Transactional
    public DireccionResponse actualizar(String email, Long id, DireccionRequest req) {
        Usuario usuario = getUsuario(email);
        Direccion d = direccionRepository.findById(id)
            .filter(dir -> dir.getUsuario().getId().equals(usuario.getId()))
            .orElseThrow(() -> new ApiException("Dirección no encontrada", HttpStatus.NOT_FOUND));

        d.setAlias(req.getAlias());
        d.setCalle(req.getCalle());
        d.setCiudad(req.getCiudad());
        d.setRegion(req.getRegion());
        d.setCodigoPostal(req.getCodigoPostal());

        return DireccionResponse.from(direccionRepository.save(d));
    }

    @Transactional
    public void eliminar(String email, Long id) {
        Usuario usuario = getUsuario(email);
        Direccion d = direccionRepository.findById(id)
            .filter(dir -> dir.getUsuario().getId().equals(usuario.getId()))
            .orElseThrow(() -> new ApiException("Dirección no encontrada", HttpStatus.NOT_FOUND));

        boolean eraPrincipal = d.isEsPrincipal();
        direccionRepository.delete(d);

        if (eraPrincipal) {
            direccionRepository
                .findByUsuarioOrderByEsPrincipalDescFechaCreacionAsc(usuario)
                .stream().findFirst()
                .ifPresent(primera -> {
                    primera.setEsPrincipal(true);
                    direccionRepository.save(primera);
                });
        }
    }

    @Transactional
    public List<DireccionResponse> setPrincipal(String email, Long id) {
        Usuario usuario = getUsuario(email);
        List<Direccion> todas = direccionRepository
            .findByUsuarioOrderByEsPrincipalDescFechaCreacionAsc(usuario);

        todas.forEach(dir -> {
            dir.setEsPrincipal(dir.getId().equals(id));
            direccionRepository.save(dir);
        });

        return todas.stream().map(DireccionResponse::from).collect(Collectors.toList());
    }
}
