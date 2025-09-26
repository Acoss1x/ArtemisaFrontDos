package co.edu.unbosque.service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;

import com.google.gson.Gson;

import co.edu.unbosque.model.LinkValiosoDTO;

/**
 * Servicio para consumir el backend relacionado con {@link LinkValiosoDTO}.
 * Permite realizar operaciones CRUD mediante peticiones HTTP.
 */
public class LinkValiosoService {

	/** Cliente HTTP usado para las peticiones. */
    private static final HttpClient httpClient = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    /**
     * Obtiene todos los enlaces registrados.
     *
     * @param url endpoint del backend
     * @return lista de enlaces o {@code null} en caso de error
     */
    public static List<LinkValiosoDTO> doGetAll(String url) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .header("Content-Type", "application/json")
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            LinkValiosoDTO[] array = new Gson().fromJson(response.body(), LinkValiosoDTO[].class);
            return Arrays.asList(array);
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Consulta un enlace específico por su identificador.
     *
     * @param url endpoint del backend con el ID
     * @return enlace encontrado o {@code null} si no existe
     */
    public static LinkValiosoDTO doGetById(String url) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .header("Content-Type", "application/json")
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return new Gson().fromJson(response.body(), LinkValiosoDTO.class);
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Envía una petición POST para registrar un nuevo enlace.
     *
     * @param url  endpoint del backend
     * @param link objeto con los datos del enlace
     * @return código y respuesta del servidor
     */
    public static String doPost(String url, LinkValiosoDTO link) {
        try {
            String json = new Gson().toJson(link);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .header("Content-Type", "application/json")
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() + " " + response.body();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return "500 Error interno";
        }
    }

    /**
     * Envía una petición PUT para actualizar un enlace.
     *
     * @param url  endpoint del backend con el ID
     * @param link objeto con los datos actualizados
     * @return código y respuesta del servidor
     */
    public static String doPut(String url, LinkValiosoDTO link) {
        try {
            String json = new Gson().toJson(link);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .PUT(HttpRequest.BodyPublishers.ofString(json))
                    .header("Content-Type", "application/json")
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() + " " + response.body();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return "500 Error interno";
        }
    }

    /**
     * Envía una petición DELETE para eliminar un enlace.
     *
     * @param url endpoint del backend con el ID
     * @return código y respuesta del servidor
     */
    public static String doDelete(String url) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .DELETE()
                    .header("Content-Type", "application/json")
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() + " " + response.body();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return "500 Error interno";
        }
    }
}

