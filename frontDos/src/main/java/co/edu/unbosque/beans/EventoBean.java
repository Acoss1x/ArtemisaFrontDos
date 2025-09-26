package co.edu.unbosque.beans;

import java.io.Serializable;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.primefaces.event.SelectEvent;
import org.primefaces.model.DefaultScheduleEvent;
import org.primefaces.model.DefaultScheduleModel;
import org.primefaces.model.ScheduleModel;

import co.edu.unbosque.model.EventoDTO;
import co.edu.unbosque.service.EventoService;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

/**
 * Bean encargado de manejar la lógica de la vista para la gestión de eventos.
 * Permite crear, listar, actualizar, eliminar y buscar eventos a través del
 * consumo del servicio {@link EventoService}. 
 * Además, los eventos se cargan en un calendario interactivo usando PrimeFaces.
 */
@Named("eventoBean")
@ViewScoped
public class EventoBean implements Serializable {

	
    private static final long serialVersionUID = 1L;
    
    /** Modelo del calendario utilizado por PrimeFaces. */
    private ScheduleModel eventModel;
    /** Lista de todos los eventos cargados desde el backend. */
    private List<EventoDTO> eventos = new ArrayList<>();
    /** Objeto temporal para la creación de un nuevo evento. */
    private EventoDTO eventoNuevo = new EventoDTO();
    /** Evento actualmente seleccionado desde la vista o calendario. */
    private EventoDTO eventoSeleccionado = new EventoDTO();
    /** Identificador usado para eliminar un evento específico. */
    private Long idEliminar;
    /** Identificador usado para actualizar un evento específico. */
    private Long idActualizar;

    /**
     * Constructor que inicializa la carga de eventos al instanciar el bean.
     */
    public EventoBean() {
        cargarEventos();
    }
    /**
     * Carga todos los eventos desde el backend y los agrega al modelo del calendario.
     */
    public void cargarEventos() {
        eventos = EventoService.doGetAll("http://localhost:8081/evento");

        eventModel = new DefaultScheduleModel();

        if (eventos != null) {
        	for (EventoDTO e : eventos) {
        	    if (e.getFechaInicio() != null) {
        	        DefaultScheduleEvent<?> ev = DefaultScheduleEvent.builder()
        	                .title(e.getTitulo())
        	                .description(e.getDescripcion())
        	                .startDate(e.getFechaInicio())
        	                .endDate(e.getFechaInicio().plusHours(1)) // ahora seguro no es null
        	                .data(e)
        	                .build();
        	        eventModel.addEvent(ev);
        	    } else {
        	        System.out.println("Evento sin fechaInicio: " + e.getTitulo());
        	    }
        	}
        }
    }
    /**
     * Envía un nuevo evento al backend para su creación.
     * Al completarse, recarga la lista de eventos.
     */
    public void crearEvento() {
        String json = EventoService.getGson().toJson(eventoNuevo);
        String respuesta = EventoService.doPost("http://localhost:8081/evento", json);
        mostrarMensaje(respuesta);
        cargarEventos();
        eventoNuevo = new EventoDTO();
    }
    /**
     * Actualiza un evento existente en el backend usando los datos del evento seleccionado.
     */
    public void actualizarEvento() {
        if (eventoSeleccionado != null && eventoSeleccionado.getId() != null) {
            String json = EventoService.getGson().toJson(eventoSeleccionado);
            String respuesta = EventoService.doPut("http://localhost:8081/evento/" + eventoSeleccionado.getId(), json);
            mostrarMensaje(respuesta);
            cargarEventos();
        }
    }
    /**
     * Elimina un evento por su ID a través del backend.
     * Si no se ha especificado ID, muestra un mensaje de advertencia.
     */
    public void eliminarEventoPorId() {
        if (idEliminar != null) {
            String respuesta = EventoService.doDelete("http://localhost:8081/evento/" + idEliminar);
            mostrarMensaje(respuesta);
            cargarEventos();
            idEliminar = null;
        } else {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, "Error", "Debes ingresar un ID válido"));
        }
    }
    /**
     * Busca un evento por su ID en el backend y lo asigna como evento seleccionado.
     * 
     * @param id identificador del evento a buscar
     */
    public void buscarEventoPorId(Long id) {
        try {
            EventoDTO ev = EventoService.doGetById("http://localhost:8081/evento/" + id);
            if (ev != null) {
                this.eventoSeleccionado = ev;
            } else {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, "No encontrado", "No existe un evento con ese ID"));
            }
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo buscar el evento"));
            e.printStackTrace();
        }
    }
    /**
     * Muestra un mensaje en la interfaz según la respuesta recibida del backend.
     * 
     * @param respuesta código y contenido de la respuesta HTTP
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
     * Maneja la selección de un evento en el calendario y lo asigna como evento seleccionado.
     * 
     * @param selectEvent evento seleccionado desde PrimeFaces
     */
    public void onEventSelect(SelectEvent<DefaultScheduleEvent<?>> selectEvent) {
        DefaultScheduleEvent<?> scheduleEvent = selectEvent.getObject();
        this.eventoSeleccionado = (EventoDTO) scheduleEvent.getData();
    }

    /**
     * Devuelve la fecha de inicio del evento seleccionado en formato legible.
     * 
     * @return fecha formateada o cadena vacía si no hay fecha
     */
    public String getStartDateFormatted() {
        if (eventoSeleccionado != null && eventoSeleccionado.getFechaInicio() != null) {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            return eventoSeleccionado.getFechaInicio().format(fmt);
        }
        return "";
    }
    
    

    public List<EventoDTO> getEventos() {
        return eventos;
    }

    public EventoDTO getEventoNuevo() {
        return eventoNuevo;
    }

    public void setEventoNuevo(EventoDTO eventoNuevo) {
        this.eventoNuevo = eventoNuevo;
    }

    public EventoDTO getEventoSeleccionado() {
        return eventoSeleccionado;
    }

    public void setEventoSeleccionado(EventoDTO eventoSeleccionado) {
        this.eventoSeleccionado = eventoSeleccionado;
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

	public ScheduleModel getEventModel() {
		return eventModel;
	}

	public void setEventModel(ScheduleModel eventModel) {
		this.eventModel = eventModel;
	}

	public void setEventos(List<EventoDTO> eventos) {
		this.eventos = eventos;
	}
	/**
     * Devuelve la URL asociada al evento seleccionado.
     * 
     * @return URL del evento o "#" si no existe
     */
	public String getEventoUrl() {
	    if (eventoSeleccionado != null && eventoSeleccionado.getUrl() != null) {
	        return eventoSeleccionado.getUrl();
	    }
	    return "#"; 
	}
    
    
}
