package org.alixar.daw2.mariojurado.dwese2627_OpenDevCrud_webapp_mariojurado.repositories;

import org.alixar.daw2.mariojurado.dwese2627_OpenDevCrud_webapp_mariojurado.entities.Proyecto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * DAO de la entidad Proyecto.
 *
 * @author Mario
 * @version 1.0
 */
public interface ProyectoRepository extends JpaRepository<Proyecto, Long> {

    List<Proyecto> listProyectosPage(int page, int size, String sortField, String sortDir);

    long countProyectos();

    Proyecto getProyectoById(Long id);

    boolean existsProyectoById(Long id);

    boolean existsProyectoByNombre(String nombre);

    boolean existsProyectoByNombreAndNotId(String nombre, Long id);

    void insertProyecto(Proyecto proyecto);

    void updateProyecto(Proyecto proyecto);

    void deleteProyecto(Long id);


    //
    @Override
    @EntityGraph(attributePaths = "usuario")
    Page<Proyecto> findAll(Pageable pageable);

    @Override
    @EntityGraph(attributePaths = "usuario")
    Optional<Proyecto> findById(Long id);

    boolean existsByNombreIgnoreCase(String nombre);
    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
}
