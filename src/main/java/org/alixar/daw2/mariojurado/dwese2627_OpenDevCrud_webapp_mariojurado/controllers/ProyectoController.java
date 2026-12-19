package org.alixar.daw2.mariojurado.dwese2627_OpenDevCrud_webapp_mariojurado.controllers;

import jakarta.validation.Valid;
import org.alixar.daw2.mariojurado.dwese2627_OpenDevCrud_webapp_mariojurado.dtos.*;
import org.alixar.daw2.mariojurado.dwese2627_OpenDevCrud_webapp_mariojurado.entities.Proyecto;
import org.alixar.daw2.mariojurado.dwese2627_OpenDevCrud_webapp_mariojurado.entities.Usuario;
import org.alixar.daw2.mariojurado.dwese2627_OpenDevCrud_webapp_mariojurado.mappers.ProyectoMapper;
import org.alixar.daw2.mariojurado.dwese2627_OpenDevCrud_webapp_mariojurado.mappers.UsuarioMapper;
import org.alixar.daw2.mariojurado.dwese2627_OpenDevCrud_webapp_mariojurado.repositories.ProyectoRepository;
import org.alixar.daw2.mariojurado.dwese2627_OpenDevCrud_webapp_mariojurado.repositories.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Controlador del CRUD de proyectos.
 * <p>
 * Trabaja directamente con los repositories de Spring Data
 * ({@link ProyectoRepository} y {@link UsuarioRepository}).
 * </p>
 *
 * @author Mario
 * @version 2.0
 */
@Controller
@RequestMapping("/proyectos")
public class ProyectoController {

    private static final Logger logger = LoggerFactory.getLogger(ProyectoController.class);

    @Autowired
    private MessageSource messageSource;

    // Repository para gestionar las operaciones de los proyectos en la base de datos
    @Autowired
    private ProyectoRepository proyectoRepository;

    // Repository para cargar los usuarios del select del formulario
    @Autowired
    private UsuarioRepository usuarioRepository;


    /**
     * Lista paginada de proyectos usando el {@link Pageable} estándar de Spring Data.
     * La vista trabajará directamente con un objeto {@link Page} (contenido + metadatos).
     *
     * @param pageable paginación/ordenación (page, size, sort) resuelta automáticamente desde la URL
     * @param model    modelo para la vista
     * @param locale   idioma actual para los mensajes
     * @return plantilla Thymeleaf del listado
     */
    @GetMapping
    public String listProyectos(
            @PageableDefault(size = 10, sort = "nombre", direction = Sort.Direction.ASC) Pageable pageable,
            Model model,
            Locale locale) {

        logger.info("Listando proyectos page={}, size={}, sort={}",
                pageable.getPageNumber(), pageable.getPageSize(), pageable.getSort());

        try {
            Page<ProyectoDTO> listProyectosDTOs = proyectoRepository.findAll(pageable).map(ProyectoMapper::toDTO);

            logger.info("Se han cargado {} proyectos en la página {}.",
                    listProyectosDTOs.getNumberOfElements(), listProyectosDTOs.getNumber());

            model.addAttribute("page", listProyectosDTOs);

            // Para mantener el sort actual en los enlaces de la vista (sort=campo,asc|desc)
            String sortParam = "nombre,asc";
            if (listProyectosDTOs.getSort().isSorted()) {
                Sort.Order order = listProyectosDTOs.getSort().iterator().next();
                sortParam = order.getProperty() + "," + order.getDirection().name().toLowerCase();
            }
            model.addAttribute("sortParam", sortParam);

        } catch (Exception e) {
            logger.error("Error al listar los proyectos: {}", e.getMessage(), e);
            String errorMessage = messageSource.getMessage("msg.proyecto-controller.list.error", null, locale);
            model.addAttribute("errorMessage", errorMessage);
        }

        return "views/proyecto/proyecto-list";
    }


    /**
     * Muestra el detalle de un proyecto con los datos de su usuario.
     * <p>
     * Se carga el proyecto junto con su usuario (fetch) para evitar
     * {@code LazyInitializationException}.
     * </p>
     */
    @GetMapping("/detail")
    public String showDetail(@RequestParam("id") Long id,
                             Model model,
                             RedirectAttributes redirectAttributes,
                             Locale locale) {

        logger.info("Mostrando detalle del proyecto con ID {}", id);

        try {
            // Cargar el proyecto junto con su usuario (fetch) para evitar LazyInitializationException
            Optional<Proyecto> proyectoOpt = proyectoRepository.findByIdWithUsuario(id);

            if (proyectoOpt.isEmpty()) {
                logger.warn("No se encontró el proyecto con ID {}", id);
                String msg = messageSource.getMessage("msg.proyecto-controller.detail.notFound", null, locale);
                redirectAttributes.addFlashAttribute("errorMessage", msg);
                return "redirect:/proyectos";
            }

            Proyecto proyecto = proyectoOpt.get();

            // Mapear Entity -> DTO de detalle (incluye usuario)
            ProyectoDetailDTO proyectoDTO = ProyectoMapper.toDetailDTO(proyecto);
            model.addAttribute("proyecto", proyectoDTO);

            return "views/proyecto/proyecto-detail";

        } catch (Exception e) {
            logger.error("Error al obtener el detalle del proyecto {}: {}", id, e.getMessage(), e);
            String msg = messageSource.getMessage("msg.proyecto-controller.detail.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", msg);
            return "redirect:/proyectos";
        }
    }


    /**
     * Muestra el formulario para crear un proyecto.
     */
    @GetMapping("/new")
    public String showNewForm(Model model) {
        logger.info("Mostrando formulario para nuevo proyecto.");
        model.addAttribute("proyecto", new ProyectoCreateDTO());
        model.addAttribute("usuarios", listUsuariosForSelect());
        return "views/proyecto/proyecto-form";
    }


    /**
     * Muestra el formulario para editar un proyecto.
     */
    @GetMapping("/edit")
    public String showEditForm(@RequestParam("id") Long id,
                               Model model,
                               RedirectAttributes redirectAttributes,
                               Locale locale) {

        logger.info("Mostrando formulario de edición para el proyecto con ID {}", id);

        try {
            // Spring Data: findById devuelve Optional
            Optional<Proyecto> proyectoOpt = proyectoRepository.findById(id);

            if (proyectoOpt.isEmpty()) {
                logger.warn("No se encontró el proyecto con ID {}", id);
                String msg = messageSource.getMessage("msg.proyecto-controller.detail.notFound", null, locale);
                redirectAttributes.addFlashAttribute("errorMessage", msg);
                return "redirect:/proyectos";
            }

            Proyecto proyecto = proyectoOpt.get();
            ProyectoUpdateDTO proyectoDTO = ProyectoMapper.toUpdateDTO(proyecto);

            model.addAttribute("proyecto", proyectoDTO);
            model.addAttribute("usuarios", listUsuariosForSelect());

        } catch (Exception e) {
            logger.error("Error al obtener el proyecto con ID {}: {}", id, e.getMessage(), e);
            String msg = messageSource.getMessage("msg.proyecto-controller.edit.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", msg);
            return "redirect:/proyectos";
        }

        return "views/proyecto/proyecto-form";
    }


    /**
     * Inserta un proyecto nuevo. La fecha de creación se pone aquí.
     */
    @PostMapping("/insert")
    public String insertProyecto(@Valid @ModelAttribute("proyecto") ProyectoCreateDTO proyectoDTO,
                                 BindingResult result,
                                 Model model,
                                 RedirectAttributes redirectAttributes,
                                 Locale locale) {

        logger.info("Insertando nuevo proyecto con nombre {}", proyectoDTO.getNombre());

        try {
            validarFechaFinalizacion(proyectoDTO.getFase(), proyectoDTO.getFechaFinalizacion(), result);

            if (result.hasErrors()) {
                model.addAttribute("usuarios", listUsuariosForSelect());
                return "views/proyecto/proyecto-form";
            }

            if (proyectoRepository.existsByNombre(proyectoDTO.getNombre())) {
                logger.warn("El nombre del proyecto {} ya existe.", proyectoDTO.getNombre());
                result.rejectValue("nombre", "msg.proyecto-controller.insert.nombreExist");
                model.addAttribute("usuarios", listUsuariosForSelect());
                return "views/proyecto/proyecto-form";
            }

            Optional<Usuario> usuarioOpt = usuarioRepository.findById(proyectoDTO.getUsuarioId());
            if (usuarioOpt.isEmpty()) {
                logger.warn("No se encontró el usuario con ID {}", proyectoDTO.getUsuarioId());
                result.rejectValue("usuarioId", "msg.proyecto-controller.usuario.notFound");
                model.addAttribute("usuarios", listUsuariosForSelect());
                return "views/proyecto/proyecto-form";
            }

            // Mapear DTO -> Entity y persistir
            Proyecto proyecto = ProyectoMapper.toEntity(proyectoDTO, usuarioOpt.get());
            proyecto.setFechaCreacion(LocalDateTime.now());
            proyectoRepository.save(proyecto);
            logger.info("Proyecto {} insertado con éxito.", proyecto.getNombre());

            String successMessage = messageSource.getMessage("msg.proyecto-controller.insert.success", null, locale);
            redirectAttributes.addFlashAttribute("successMessage", successMessage);

        } catch (Exception e) {
            logger.error("Error al insertar el proyecto {}: {}", proyectoDTO.getNombre(), e.getMessage(), e);
            String errorMessage = messageSource.getMessage("msg.proyecto-controller.insert.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
            return "redirect:/proyectos/new";
        }

        return "redirect:/proyectos";
    }


    /**
     * Actualiza un proyecto existente.
     */
    @PostMapping("/update")
    public String updateProyecto(@Valid @ModelAttribute("proyecto") ProyectoUpdateDTO proyectoDTO,
                                 BindingResult result,
                                 Model model,
                                 RedirectAttributes redirectAttributes,
                                 Locale locale) {

        logger.info("Actualizando proyecto con ID {}", proyectoDTO.getId());

        try {
            validarFechaFinalizacion(proyectoDTO.getFase(), proyectoDTO.getFechaFinalizacion(), result);

            if (result.hasErrors()) {
                model.addAttribute("usuarios", listUsuariosForSelect());
                return "views/proyecto/proyecto-form";
            }

            if (proyectoRepository.existsByNombreAndIdNot(proyectoDTO.getNombre(), proyectoDTO.getId())) {
                logger.warn("El nombre del proyecto {} ya existe para otro proyecto.", proyectoDTO.getNombre());
                result.rejectValue("nombre", "msg.proyecto-controller.update.nombreExist");
                model.addAttribute("usuarios", listUsuariosForSelect());
                return "views/proyecto/proyecto-form";
            }

            // Cargar entidad existente (Spring Data -> Optional)
            Optional<Proyecto> proyectoOpt = proyectoRepository.findById(proyectoDTO.getId());
            if (proyectoOpt.isEmpty()) {
                logger.warn("No se encontró el proyecto con ID {}", proyectoDTO.getId());
                String notFound = messageSource.getMessage("msg.proyecto-controller.detail.notFound", null, locale);
                redirectAttributes.addFlashAttribute("errorMessage", notFound);
                return "redirect:/proyectos";
            }

            Optional<Usuario> usuarioOpt = usuarioRepository.findById(proyectoDTO.getUsuarioId());
            if (usuarioOpt.isEmpty()) {
                logger.warn("No se encontró el usuario con ID {}", proyectoDTO.getUsuarioId());
                result.rejectValue("usuarioId", "msg.proyecto-controller.usuario.notFound");
                model.addAttribute("usuarios", listUsuariosForSelect());
                return "views/proyecto/proyecto-form";
            }

            Proyecto proyecto = proyectoOpt.get();
            ProyectoMapper.copyToExistingEntity(proyectoDTO, proyecto, usuarioOpt.get());
            // Spring Data: save() actualiza si el id existe
            proyectoRepository.save(proyecto);
            logger.info("Proyecto con ID {} actualizado con éxito.", proyecto.getId());

            String successMessage = messageSource.getMessage("msg.proyecto-controller.update.success", null, locale);
            redirectAttributes.addFlashAttribute("successMessage", successMessage);

        } catch (Exception e) {
            logger.error("Error al actualizar el proyecto con ID {}: {}", proyectoDTO.getId(), e.getMessage(), e);
            String errorMessage = messageSource.getMessage("msg.proyecto-controller.update.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
            return "redirect:/proyectos/edit?id=" + proyectoDTO.getId();
        }

        return "redirect:/proyectos";
    }


    /**
     * Elimina un proyecto de la base de datos.
     */
    @PostMapping("/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteProyecto(@RequestParam("id") Long id,
                                 RedirectAttributes redirectAttributes,
                                 Locale locale) {

        logger.info("Eliminando proyecto con ID {}", id);

        try {
            // (Recomendable) comprobar existencia antes de borrar
            Optional<Proyecto> proyectoOpt = proyectoRepository.findById(id);
            if (proyectoOpt.isEmpty()) {
                logger.warn("No se encontró el proyecto con ID {}", id);
                String notFound = messageSource.getMessage("msg.proyecto-controller.detail.notFound", null, locale);
                redirectAttributes.addFlashAttribute("errorMessage", notFound);
                return "redirect:/proyectos";
            }

            proyectoRepository.deleteById(id);
            logger.info("Proyecto con ID {} eliminado con éxito.", id);

            String successMessage = messageSource.getMessage("msg.proyecto-controller.delete.success", null, locale);
            redirectAttributes.addFlashAttribute("successMessage", successMessage);

        } catch (Exception e) {
            logger.error("Error al eliminar el proyecto con ID {}: {}", id, e.getMessage(), e);
            String errorMessage = messageSource.getMessage("msg.proyecto-controller.delete.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
        }

        return "redirect:/proyectos";
    }


    /**
     * Vuelve al formulario si se cambia de idioma después de un error al crear o editar.
     */
    @GetMapping({"/insert", "/update"})
    public String redirectToForm(@RequestParam(value = "id", required = false) Long id) {
        return (id == null) ? "redirect:/proyectos/new" : "redirect:/proyectos/edit?id=" + id;
    }


    /**
     * Comprueba la fecha de finalización: obligatoria si el proyecto está finalizado
     * y no puede ser posterior a la fecha actual.
     */
    private void validarFechaFinalizacion(String fase, LocalDateTime fechaFinalizacion, BindingResult result) {
        if (result.hasFieldErrors("fechaFinalizacion")) {
            return;
        }
        if ("FINALIZADO".equals(fase) && fechaFinalizacion == null) {
            result.rejectValue("fechaFinalizacion", "msg.proyecto.fechaFinalizacion.required");
        } else if (fechaFinalizacion != null && fechaFinalizacion.isAfter(LocalDateTime.now())) {
            result.rejectValue("fechaFinalizacion", "msg.proyecto.fechaFinalizacion.future");
        }
    }


    /**
     * Devuelve los usuarios (ordenados por email) para el select del formulario.
     */
    private List<UsuarioDTO> listUsuariosForSelect() {
        return UsuarioMapper.toDTOList(usuarioRepository.findAll(Sort.by("email")));
    }
}
