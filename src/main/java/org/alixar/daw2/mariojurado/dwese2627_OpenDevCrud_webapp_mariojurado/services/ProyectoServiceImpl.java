package org.alixar.daw2.mariojurado.dwese2627_OpenDevCrud_webapp_mariojurado.services;

import org.alixar.daw2.mariojurado.dwese2627_OpenDevCrud_webapp_mariojurado.dtos.*;
import org.alixar.daw2.mariojurado.dwese2627_OpenDevCrud_webapp_mariojurado.entities.Proyecto;
import org.alixar.daw2.mariojurado.dwese2627_OpenDevCrud_webapp_mariojurado.entities.Usuario;
import org.alixar.daw2.mariojurado.dwese2627_OpenDevCrud_webapp_mariojurado.exceptions.DuplicateResourceException;
import org.alixar.daw2.mariojurado.dwese2627_OpenDevCrud_webapp_mariojurado.exceptions.ResourceNotFoundException;
import org.alixar.daw2.mariojurado.dwese2627_OpenDevCrud_webapp_mariojurado.mappers.ProyectoMapper;
import org.alixar.daw2.mariojurado.dwese2627_OpenDevCrud_webapp_mariojurado.repositories.ProyectoRepository;
import org.alixar.daw2.mariojurado.dwese2627_OpenDevCrud_webapp_mariojurado.repositories.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Implementación del servicio del CRUD de proyectos.
 *
 * @author Mario
 * @version 1.0
 */
@Service
@Transactional
public class ProyectoServiceImpl implements ProyectoService {

    private static final Logger logger = LoggerFactory.getLogger(ProyectoServiceImpl.class);

    @Autowired
    private ProyectoRepository proyectoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    /**
     * Devuelve un listado paginado y ordenado de proyectos.
     *
     * @param pageable paginación y ordenación
     * @return página de {@link ProyectoDTO}
     */
    @Override
    @Transactional(readOnly = true)
    public Page<ProyectoDTO> list(Pageable pageable) {
        logger.info("Listing proyectos with pagination: {}", pageable);

        Page<ProyectoDTO> proyectos = proyectoRepository.findAll(pageable)
                .map(ProyectoMapper::toDTO);

        logger.info("Retrieved {} proyectos from a total of {}.",
                proyectos.getNumberOfElements(), proyectos.getTotalElements());

        return proyectos;
    }

    /**
     * Devuelve el detalle de un proyecto con su usuario.
     */
    @Override
    @Transactional(readOnly = true)
    public ProyectoDetailDTO getDetail(Long id) {
        Proyecto proyecto = proyectoRepository.findByIdWithUsuario(id)
                .orElseThrow(() -> new ResourceNotFoundException("proyecto", "id", id));
        return ProyectoMapper.toDetailDTO(proyecto);
    }

    /**
     * Devuelve los datos de un proyecto para el formulario de edición.
     */
    @Override
    @Transactional(readOnly = true)
    public ProyectoUpdateDTO getForEdit(Long id) {
        Proyecto proyecto = proyectoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("proyecto", "id", id));
        return ProyectoMapper.toUpdateDTO(proyecto);
    }

    /**
     * Crea un proyecto nuevo. La fecha de creación se pone aquí.
     */
    @Override
    public void create(ProyectoCreateDTO dto) {
        if (proyectoRepository.existsByNombre(dto.getNombre())) {
            throw new DuplicateResourceException("proyecto", "nombre", dto.getNombre());
        }

        Usuario usuario = findUsuario(dto.getUsuarioId());
        Proyecto proyecto = ProyectoMapper.toEntity(dto, usuario);
        proyecto.setFechaCreacion(LocalDateTime.now());

        proyectoRepository.save(proyecto);
        logger.info("Proyecto {} insertado con éxito.", proyecto.getNombre());
    }

    /**
     * Actualiza un proyecto existente.
     */
    @Override
    public void update(ProyectoUpdateDTO dto) {
        if (proyectoRepository.existsByNombreAndIdNot(dto.getNombre(), dto.getId())) {
            throw new DuplicateResourceException("proyecto", "nombre", dto.getNombre());
        }

        Proyecto proyecto = proyectoRepository.findById(dto.getId())
                .orElseThrow(() -> new ResourceNotFoundException("proyecto", "id", dto.getId()));

        Usuario usuario = findUsuario(dto.getUsuarioId());
        ProyectoMapper.copyToExistingEntity(dto, proyecto, usuario);
        proyectoRepository.save(proyecto);
        logger.info("Proyecto con ID {} actualizado con éxito.", proyecto.getId());
    }

    /**
     * Elimina un proyecto por su id.
     */
    @Override
    public void delete(Long id) {
        if (proyectoRepository.findById(id).isEmpty()) {
            throw new ResourceNotFoundException("proyecto", "id", id);
        }
        proyectoRepository.deleteById(id);
    }

    /**
     * Busca el usuario elegido en el formulario. Lanza excepción si no existe.
     */
    private Usuario findUsuario(Long usuarioId) {
        return usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("usuario", "id", usuarioId));
    }
}
