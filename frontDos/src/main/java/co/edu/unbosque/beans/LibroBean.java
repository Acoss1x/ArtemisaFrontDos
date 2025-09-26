package co.edu.unbosque.beans;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import co.edu.unbosque.model.LibroDTO;
import co.edu.unbosque.service.LibroService;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

/**
 * Bean encargado de la gestión de libros en la capa de presentación.
 * Permite crear, listar, actualizar, buscar y eliminar libros a través del
 * consumo del servicio {@link LibroService}.
 */
@Named("libroBean")
@ViewScoped
public class LibroBean implements Serializable {

    private static final long serialVersionUID = 1L;
    /** Lista de todos los libros cargados desde el backend. */
    private List<LibroDTO> libros = new ArrayList<>();
    /** Objeto temporal usado para la creación de un nuevo libro. */
    private LibroDTO libroNuevo = new LibroDTO();
    /** Libro actualmente seleccionado desde la vista. */
    private LibroDTO libroSeleccionado = new LibroDTO();
    /** Identificador usado para eliminar un libro por ID. */
    private Long idEliminar;
    /**
     * Constructor que inicializa la carga de libros al instanciar el bean.
     */
    public LibroBean() {
        cargarLibros();
    }
    /**
     * Carga todos los libros desde el backend y los almacena en la lista.
     */
    public void cargarLibros() {
        libros = LibroService.doGetAll("http://localhost:8081/libro");
    }
    /**
     * Envía un nuevo libro al backend para su creación.
     * Al finalizar, recarga la lista de libros.
     */
    public void crearLibro() {
        String json = new com.google.gson.Gson().toJson(libroNuevo);
        String respuesta = LibroService.doPost("http://localhost:8081/libro", json);
        mostrarMensaje(respuesta);
        cargarLibros();
        libroNuevo = new LibroDTO();
    }
    /**
     * Actualiza un libro existente en el backend usando los datos
     * del libro actualmente seleccionado.
     */
    public void actualizarLibro() {
        if (libroSeleccionado != null) {
            System.out.println("ID a actualizar: " + libroSeleccionado.getId());
            String json = new com.google.gson.Gson().toJson(libroSeleccionado);
            String respuesta = LibroService.doPut("http://localhost:8081/libro/" + libroSeleccionado.getId(), json);
            mostrarMensaje(respuesta);
            cargarLibros();
        }
    }
    /**
     * Elimina un libro actualmente seleccionado en la vista.
     * Si no hay selección, no realiza ninguna acción.
     */
    public void eliminarLibro() {
        if (libroSeleccionado != null) {
            String respuesta = LibroService.doDelete("http://localhost:8081/libro/" + libroSeleccionado.getId());
            mostrarMensaje(respuesta);
            cargarLibros();
            libroSeleccionado = null;
        }
    }
    /**
     * Busca un libro por su ID en el backend y lo asigna como libro seleccionado.
     *
     * @param id identificador del libro a buscar
     */
    public void buscarLibroPorId(Long id) {
        try {
            LibroDTO libro = LibroService.doGetById("http://localhost:8081/libro/" + id);
            if (libro != null) {
                this.libroSeleccionado = libro;
            } else {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, "No encontrado", "No existe un libro con ese ID"));
            }
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo buscar el libro"));
            e.printStackTrace();
        }
    }
    /**
     * Elimina un libro directamente usando su ID.
     * Si el ID no es válido, muestra un mensaje de advertencia.
     */
    public void eliminarLibroPorId() {
        if (idEliminar != null) {
            String respuesta = LibroService.doDelete("http://localhost:8081/libro/" + idEliminar);
            mostrarMensaje(respuesta);
            cargarLibros();
            idEliminar = null;
        } else {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, "Error", "Debes ingresar un ID válido"));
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
     * Asigna el libro seleccionado desde un evento de la vista.
     *
     * @param event evento de acción que contiene el libro seleccionado
     */
    public void seleccionarLibro(ActionEvent event) {
        this.libroSeleccionado = (LibroDTO) event.getComponent().getAttributes().get("libro");
    }

    public List<LibroDTO> getLibros() {
        return libros;
    }

    public void setLibros(List<LibroDTO> libros) {
        this.libros = libros;
    }

    public LibroDTO getLibroNuevo() {
        return libroNuevo;
    }

    public void setLibroNuevo(LibroDTO libroNuevo) {
        this.libroNuevo = libroNuevo;
    }

    public LibroDTO getLibroSeleccionado() {
        return libroSeleccionado;
    }

    public void setLibroSeleccionado(LibroDTO libroSeleccionado) {
        this.libroSeleccionado = libroSeleccionado;
    }

    public Long getIdEliminar() {
        return idEliminar;
    }

    public void setIdEliminar(Long idEliminar) {
        this.idEliminar = idEliminar;
    }
}

