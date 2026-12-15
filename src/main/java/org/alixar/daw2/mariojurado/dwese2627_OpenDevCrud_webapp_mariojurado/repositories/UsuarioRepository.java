package org.alixar.daw2.mariojurado.dwese2627_OpenDevCrud_webapp_mariojurado.repositories;

import org.alixar.daw2.mariojurado.dwese2627_OpenDevCrud_webapp_mariojurado.entities.Proyecto;
import org.alixar.daw2.mariojurado.dwese2627_OpenDevCrud_webapp_mariojurado.entities.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * DAO de la entidad Usuario.
 *
 * @author Mario
 * @version 1.0
 */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
}
