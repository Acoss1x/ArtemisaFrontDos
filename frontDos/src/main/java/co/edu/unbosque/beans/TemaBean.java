package co.edu.unbosque.beans;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import co.edu.unbosque.model.TemaDTO;
import co.edu.unbosque.service.TemaService;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

/**
 * Bean encargado de gestionar los temas en la capa de presentación.
 * Permite crear, listar, actualizar, buscar y eliminar temas
 * mediante el consumo del servicio {@link TemaService}.
 */
@Named("temarioBean") 
@ViewScoped      
public class TemaBean implements Serializable {
	
	private static final long serialVersionUID = 1L;

	/** Lista de todos los temas cargados desde el backend. */
    private List<TemaDTO> temas = new ArrayList<>();

    /** Objeto temporal usado para la creación de un nuevo tema. */
    private TemaDTO temaNuevo = new TemaDTO();

    /** Tema actualmente seleccionado en la vista. */
    private TemaDTO temaSeleccionado = new TemaDTO();

    /** Identificador usado para eliminar un tema por ID. */
    private Long idEliminar;
    /**
     * Constructor que inicializa la lista de temas al instanciar el bean.
     */
    public TemaBean() {
        cargarTemas();
    }
    /**
     * Carga todos los temas desde el backend.
     */
    public void cargarTemas() {
        temas = TemaService.doGetAll("http://localhost:8081/tema");
    }
    /**
     * Envía un nuevo tema al backend para su creación.
     * Al finalizar, recarga la lista y reinicia el objeto temporal.
     */
    public void crearTema() {
        String json = new com.google.gson.Gson().toJson(temaNuevo);
        String respuesta = TemaService.doPost("http://localhost:8081/tema", json);
        mostrarMensaje(respuesta);
        cargarTemas();
        temaNuevo = new TemaDTO();
    }
    /**
     * Actualiza un tema existente en el backend
     * usando los datos del tema actualmente seleccionado.
     */
    public void actualizarTema() {
        if (temaSeleccionado != null) {
        	System.out.println("ID a actualizar: " + temaSeleccionado.getId());
            String json = new com.google.gson.Gson().toJson(temaSeleccionado);
            String respuesta = TemaService.doPut("http://localhost:8081/tema/" + temaSeleccionado.getId(), json);
            mostrarMensaje(respuesta);
            cargarTemas();
        }
    }
    /**
     * Elimina directamente el tema actualmente seleccionado.
     */
    public void eliminarTema() {
        if (temaSeleccionado != null) {
            String respuesta = TemaService.doDelete("http://localhost:8081/tema/" + temaSeleccionado.getId());
            mostrarMensaje(respuesta);
            cargarTemas();
            temaSeleccionado = null;
        }
    }
    /**
     * Muestra un mensaje en la interfaz según la respuesta
     * recibida del backend.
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
     * Asigna el tema seleccionado a partir de un evento de la vista.
     *
     * @param event evento de acción con el tema asociado
     */
    public void seleccionarTema(ActionEvent event) {
        this.temaSeleccionado = (TemaDTO) event.getComponent().getAttributes().get("tema");
    }
    /**
     * Busca un tema por su ID en el backend y lo asigna como seleccionado.
     * Si no existe, muestra un mensaje de advertencia en la interfaz.
     *
     * @param id identificador del tema a buscar
     */
    public void buscarTemaPorId(Long id) {
        try {
            TemaDTO tema = TemaService.doGetById("http://localhost:8081/tema/" + id);
            if (tema != null) {
                this.temaSeleccionado = tema;
            } else {
                FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, "No encontrado", "No existe un tema con ese ID"));
            }
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo buscar el tema"));
            e.printStackTrace();
        }
    }
    /**
     * Elimina un tema usando su identificador.
     * Si no se ha asignado un ID válido, muestra un mensaje de advertencia.
     */
    public void eliminarTemaPorId() {
        if (idEliminar != null) {
            String respuesta = TemaService.doDelete("http://localhost:8081/tema/" + idEliminar);
            mostrarMensaje(respuesta);
            cargarTemas();
            idEliminar = null;
        } else {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_WARN, "Error", "Debes ingresar un ID válido"));
        }
    }


    
	public Long getIdEliminar() {
		return idEliminar;
	}

	public void setIdEliminar(Long idEliminar) {
		this.idEliminar = idEliminar;
	}

	public List<TemaDTO> getTemas() {
		return temas;
	}

	public void setTemas(List<TemaDTO> temas) {
		this.temas = temas;
	}

	public TemaDTO getTemaNuevo() {
		return temaNuevo;
	}

	public void setTemaNuevo(TemaDTO temaNuevo) {
		this.temaNuevo = temaNuevo;
	}

	public TemaDTO getTemaSeleccionado() {
		return temaSeleccionado;
	}

	public void setTemaSeleccionado(TemaDTO temaSeleccionado) {
		this.temaSeleccionado = temaSeleccionado;
	}

	public static long getSerialversionuid() {
		return serialVersionUID;
	}
    
    

}
