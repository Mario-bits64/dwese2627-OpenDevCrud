package org.alixar.daw2.mariojurado.dwese2627_OpenDevCrud_webapp_mariojurado.repositories;

import org.alixar.daw2.mariojurado.dwese2627_OpenDevCrud_webapp_mariojurado.entities.Proyecto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;


public interface ProyectoRepository extends JpaRepository<Proyecto, Long> {


    boolean existsByNombre(String nombre);


    boolean existsByNombreAndIdNot(String nombre, Long id);

    @Override
    Optional<Proyecto> findById(Long id);

    @Query("select p from Proyecto p left join fetch p.usuario where p.id = :id")
    Optional<Proyecto> findByIdWithUsuario(@Param("id") Long id);
}
