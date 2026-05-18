package com.spicytechzz.backend.features.contacto.repository;

import com.spicytechzz.backend.features.contacto.model.ContactoMensaje;
import com.spicytechzz.backend.features.contacto.model.EstadoContacto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ContactoRepository extends JpaRepository<ContactoMensaje, Long> {
    List<ContactoMensaje> findAllByOrderByFechaCreacionDesc();
    long countByEstado(EstadoContacto estado);
    long countByEmailIgnoreCase(String email);
    Optional<ContactoMensaje> findByEmailIgnoreCaseAndTicketNumero(String email, Integer ticketNumero);
}
