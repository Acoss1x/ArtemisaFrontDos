package co.edu.unbosque.beans;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import co.edu.unbosque.model.ProblemaDTO;
import co.edu.unbosque.service.ProblemaService;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

/**
 * Bean encargado de la gestión de problemas en la capa de presentación.
 * Permite crear, listar, actualizar, buscar y eliminar registros
 * a través del consumo del servicio {@link ProblemaService}.
 */
@Named("problemaBean")
@ViewScoped
public class ProblemaBean implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Lista de todos los problemas cargados desde el backend. */
    private List<ProblemaDTO> problemas = new ArrayList<>();

    /** Objeto temporal usado para la creación de un nuevo problema. */
    private ProblemaDTO problemaNuevo = new ProblemaDTO();

    /** Problema actualmente seleccionado desde la vista. */
    private ProblemaDTO problemaSeleccionado = new ProblemaDTO();

    /** Identificador usado para eliminar un problema por ID. */
    private Long idEliminar;

    /** Identificador usado para actualizar un problema por ID. */
    private Long idActualizar;
    /**
     * Constructor que inicializa la lista de problemas al instanciar el bean.
     */
    public ProblemaBean() {
        cargarProblemas();
    }
    /**
     * Carga todos los problemas desde el backend y los almacena en la lista.
     */
    public void cargarProblemas() {
        problemas = ProblemaService.doGetAll("http://localhost:8081/problema");
    }
    /**
     * Envía un nuevo problema al backend para su creación.
     * Al finalizar, recarga la lista y reinicia el objeto temporal.
     */
    public void crearProblema() {
        String json = new com.google.gson.Gson().toJson(problemaNuevo);
        String respuesta = ProblemaService.doPost("http://localhost:8081/problema", json);
        mostrarMensaje(respuesta);
        cargarProblemas();
        problemaNuevo = new ProblemaDTO();
    }
    /**
     * Actualiza un problema existente en el backend
     * usando los datos del problema actualmente seleccionado.
     */
    public void actualizarProblema() {
        if (problemaSeleccionado != null) {
            String json = new com.google.gson.Gson().toJson(problemaSeleccionado);
            String respuesta = ProblemaService.doPut("http://localhost:8081/problema/" + problemaSeleccionado.getId(), json);
            mostrarMensaje(respuesta);
            cargarProblemas();
        }
    }
    /**
     * Elimina directamente el problema actualmente seleccionado.
     */
    public void eliminarProblema() {
        if (problemaSeleccionado != null) {
            String respuesta = ProblemaService.doDelete("http://localhost:8081/problema/" + problemaSeleccionado.getId());
            mostrarMensaje(respuesta);
            cargarProblemas();
            problemaSeleccionado = null;
        }
    }
    /**
     * Busca un problema por su ID en el backend y lo asigna como seleccionado.
     * Si no existe, muestra un mensaje de advertencia en la interfaz.
     *
     * @param id identificador del problema a buscar
     */
    public void buscarProblemaPorId(Long id) {
        try {
            ProblemaDTO problema = ProblemaService.doGetById("http://localhost:8081/problema/" + id);
            if (problema != null) {
                this.problemaSeleccionado = problema;
            } else {
                FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, "No encontrado", "No existe un problema con ese ID"));
            }
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo buscar el problema"));
            e.printStackTrace();
        }
    }
    /**
     * Elimina un problema usando su identificador.
     * Si no se ha asignado un ID válido, muestra un mensaje de advertencia.
     */
    public void eliminarProblemaPorId() {
        if (idEliminar != null) {
            String respuesta = ProblemaService.doDelete("http://localhost:8081/problema/" + idEliminar);
            mostrarMensaje(respuesta);
            cargarProblemas();
            idEliminar = null;
        } else {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_WARN, "Error", "Debes ingresar un ID válido"));
        }
    }
    /**
     * Muestra un mensaje en la interfaz según la respuesta recibida del backend.
     *
     * @param respuesta contenido de la respuesta HTTP
     */
    private void mostrarMensaje(String respuesta) {
        String[] data = respuesta.split("\n", 2);
        String code = data[0];
        String content = data.length > 1 ? data[1] : "";

        FacesMessage.Severity severity = FacesMessage.SEVERITY_INFO;
        if (code.startsWith("4") || code.startsWith("5")) {
            severity = FacesMessage.SEVERITY_ERROR;
        }
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, "Respuesta " + code, content));
    }
    /**
     * Asigna el problema seleccionado a partir de un evento de la vista.
     *
     * @param event evento de acción con el problema asociado
     */
    public void seleccionarProblema(ActionEvent event) {
        this.problemaSeleccionado = (ProblemaDTO) event.getComponent().getAttributes().get("problema");
    }

    
    
    public List<ProblemaDTO> getProblemas() {
        return problemas;
    }

    public Long getIdActualizar() {
		return idActualizar;
	}

	public void setIdActualizar(Long idActualizar) {
		this.idActualizar = idActualizar;
	}

	public void setProblemas(List<ProblemaDTO> problemas) {
        this.problemas = problemas;
    }

    public ProblemaDTO getProblemaNuevo() {
        return problemaNuevo;
    }

    public void setProblemaNuevo(ProblemaDTO problemaNuevo) {
        this.problemaNuevo = problemaNuevo;
    }

    public ProblemaDTO getProblemaSeleccionado() {
        return problemaSeleccionado;
    }

    public void setProblemaSeleccionado(ProblemaDTO problemaSeleccionado) {
        this.problemaSeleccionado = problemaSeleccionado;
    }

    public Long getIdEliminar() {
        return idEliminar;
    }

    public void setIdEliminar(Long idEliminar) {
        this.idEliminar = idEliminar;
    }
}

