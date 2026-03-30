package back_spicytechzz.backend.service;

import back_spicytechzz.backend.dto.ResenaRequest;
import back_spicytechzz.backend.dto.ResenaResponse;
import back_spicytechzz.backend.model.Producto;
import back_spicytechzz.backend.model.Resena;
import back_spicytechzz.backend.model.Usuario;
import back_spicytechzz.backend.repository.ProductoRepository;
import back_spicytechzz.backend.repository.ResenaRepository;
import back_spicytechzz.backend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ResenaService {

    private final ResenaRepository resenaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public List<ResenaResponse> obtenerResenasPorProducto(Long productoId) {
        return resenaRepository.findByProductoIdOrderByFechaCreacionDesc(productoId)
                .stream()
                .map(ResenaResponse::fromResena)
                .collect(Collectors.toList());
    }

    @Transactional
    public ResenaResponse crearResena(String email, ResenaRequest request) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Producto producto = productoRepository.findById(request.getProductoId())
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        if (request.getCalificacion() < 1 || request.getCalificacion() > 5) {
            throw new RuntimeException("La calificación debe estar entre 1 y 5 estrellas.");
        }

        // Evitar que el mismo usuario comente dos veces el mismo producto
        if (resenaRepository.findByUsuarioIdAndProductoId(usuario.getId(), producto.getId()).isPresent()) {
            throw new RuntimeException("Ya has dejado una reseña para este producto.");
        }

        Resena resena = new Resena();
        resena.setUsuario(usuario);
        resena.setProducto(producto);
        resena.setCalificacion(request.getCalificacion());
        resena.setComentario(request.getComentario());

        Resena guardada = resenaRepository.save(resena);
        return ResenaResponse.fromResena(guardada);
    }
}