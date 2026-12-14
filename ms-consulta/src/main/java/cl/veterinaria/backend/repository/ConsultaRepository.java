package cl.veterinaria.backend.repository;

import cl.veterinaria.backend.model.Consulta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConsultaRepository extends JpaRepository<Consulta, Long> {
    List<Consulta> findByCorreoIgnoreCaseOrderByFechaCreacionDesc(String correo);
}