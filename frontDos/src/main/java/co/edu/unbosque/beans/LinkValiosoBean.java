package co.edu.unbosque.beans;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import co.edu.unbosque.model.LinkValiosoDTO;
import co.edu.unbosque.service.LinkValiosoService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

/**
 * Bean encargado de la gestión de links valiosos en la capa de presentación.
 * Permite crear, listar, actualizar, buscar y eliminar registros de enlaces
 * a través del consumo del servicio {@link LinkValiosoService}.
 */
@Named("linkBean")
@ViewScoped
public class LinkValiosoBean implements Serializable {

	private static final long serialVersionUID = 1L;

	/** Lista de todos los links cargados desde el backend. */
    private List<LinkValiosoDTO> links = new ArrayList<>();

    /** Objeto temporal usado para la creación de un nuevo link. */
    private LinkValiosoDTO linkNuevo = new LinkValiosoDTO();

    /** Link actualmente seleccionado desde la vista. */
    private LinkValiosoDTO linkSeleccionado = new LinkValiosoDTO();

    /** Identificador usado para eliminar un link por ID. */
    private Long idEliminar;

    /** Identificador usado para actualizar un link por ID. */
    private Long idActualizar;
    /**
     * Método de inicialización ejecutado después de la construcción del bean.
     * Se encarga de cargar la lista inicial de links.
     */
	@PostConstruct
	public void init() {
		cargarLinks();
	}
	/**
     * Carga todos los links desde el backend y los almacena en la lista.
     * Si la respuesta es nula, inicializa la lista como vacía.
     */
	public void cargarLinks() {
		links = LinkValiosoService.doGetAll("http://localhost:8081/link");
		if (links == null) {
			links = Collections.emptyList();
		}
	}
	/**
     * Envía un nuevo link al backend para su creación.
     * Al finalizar, recarga la lista de links y reinicia el objeto temporal.
     */
	public void crearLink() {
		String respuesta = LinkValiosoService.doPost("http://localhost:8081/link", linkNuevo);
		mostrarMensaje(respuesta);
		cargarLinks();
		linkNuevo = new LinkValiosoDTO();
	}
	/**
     * Actualiza un link existente en el backend usando los datos
     * del link actualmente seleccionado.
     */
	public void actualizarLink() {
		if (linkSeleccionado != null && linkSeleccionado.getId() != null) {
			String respuesta = LinkValiosoService.doPut("http://localhost:8081/link/" + linkSeleccionado.getId(),
					linkSeleccionado);
			mostrarMensaje(respuesta);
			cargarLinks();
		}
	}
	/**
     * Elimina un link directamente usando su ID.
     * Si no se ha asignado un ID, no realiza la acción.
     */
	public void eliminarLinkPorId() {
		if (idEliminar != null) {
			String respuesta = LinkValiosoService.doDelete("http://localhost:8081/link/" + idEliminar);
			mostrarMensaje(respuesta);
			cargarLinks();
			idEliminar = null;
		}
	}
	/**
     * Busca un link por su ID en el backend y lo asigna como seleccionado.
     * Si no existe, muestra un mensaje de advertencia en la interfaz.
     *
     * @param id identificador del link a buscar
     */
	public void buscarLinkPorId(Long id) {
		LinkValiosoDTO link = LinkValiosoService.doGetById("http://localhost:8081/link/" + id);
		if (link != null) {
			this.linkSeleccionado = link;
		} else {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_WARN, "No encontrado", "No existe un link con ese ID"));
		}
	}
	/**
     * Muestra un mensaje en la interfaz según la respuesta recibida del backend.
     *
     * @param respuesta contenido de la respuesta HTTP
     */
	private void mostrarMensaje(String respuesta) {
		FacesMessage.Severity severity = FacesMessage.SEVERITY_INFO;
		if (respuesta.startsWith("4") || respuesta.startsWith("5")) {
			severity = FacesMessage.SEVERITY_ERROR;
		}
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, "Respuesta", respuesta));
	}

	
	public List<LinkValiosoDTO> getLinks() {
		return links;
	}

	public void setLinks(List<LinkValiosoDTO> links) {
		this.links = links;
	}

	public LinkValiosoDTO getLinkNuevo() {
		return linkNuevo;
	}

	public void setLinkNuevo(LinkValiosoDTO linkNuevo) {
		this.linkNuevo = linkNuevo;
	}

	public LinkValiosoDTO getLinkSeleccionado() {
		return linkSeleccionado;
	}

	public void setLinkSeleccionado(LinkValiosoDTO linkSeleccionado) {
		this.linkSeleccionado = linkSeleccionado;
	}

	public Long getIdEliminar() {
		return idEliminar;
	}

	public void setIdEliminar(Long idEliminar) {
		this.idEliminar = idEliminar;
	}

	public Long getIdActualizar() {
		return idActualizar;
	}

	public void setIdActualizar(Long idActualizar) {
		this.idActualizar = idActualizar;
	}
}
