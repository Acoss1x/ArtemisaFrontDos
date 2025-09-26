package co.edu.unbosque.service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;

import com.google.gson.Gson;

import co.edu.unbosque.model.ProblemaDTO;

/**
 * Servicio para consumir el backend relacionado con {@link ProblemaDTO}.
 * Proporciona operaciones CRUD mediante peticiones HTTP.
 */
public class ProblemaService {

	/** Cliente HTTP usado para las peticiones. */
    private static final HttpClient httpClient = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    /**
     * Envía una petición POST para crear un problema.
     *
     * @param url  endpoint del backend
     * @param json representación JSON del problema
     * @return código y respuesta del servidor
     */
    public static String doPost(String url, String json) {
        HttpRequest request = HttpRequest.newBuilder()
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .uri(URI.create(url))
                .setHeader("User-Agent", "Java 11 HttpClient Bot")
                .header("Content-Type", "application/json")
                .build();

        HttpResponse<String> response = null;
        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException | IOException e) {
            e.printStackTrace();
        }
        return response.statusCode() + "\n" + response.body();
    }

    /**
     * Consulta un problema específico por su identificador.
     *
     * @param url endpoint del backend con el ID
     * @return problema encontrado o {@code null} si no existe
     */
    public static ProblemaDTO doGetById(String url) {
        HttpRequest request = HttpRequest.newBuilder()
                .GET()
                .uri(URI.create(url))
                .setHeader("User-Agent", "Java 11 HttpClient Bot")
                .header("Content-Type", "application/json")
                .build();

        HttpResponse<String> response = null;
        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException | IOException e) {
            e.printStackTrace();
        }
        if (response != null && response.statusCode() == 200) {
            Gson g = new Gson();
            return g.fromJson(response.body(), ProblemaDTO.class);
        }
        return null;
    }

    /**
     * Obtiene todos los problemas registrados.
     *
     * @param url endpoint del backend
     * @return lista de problemas (vacía si no hay resultados)
     */
    public static ArrayList<ProblemaDTO> doGetAll(String url) {
        HttpRequest request = HttpRequest.newBuilder()
                .GET()
                .uri(URI.create(url))
                .setHeader("User-Agent", "Java 11 HttpClient Bot")
                .header("Content-Type", "application/json")
                .build();

        HttpResponse<String> response = null;
        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException | IOException e) {
            e.printStackTrace();
        }
        if (response == null) return new ArrayList<>();
        String json = response.body();
        Gson g = new Gson();
        ProblemaDTO[] temps = g.fromJson(json, ProblemaDTO[].class);
        return new ArrayList<>(Arrays.asList(temps));
    }

    /**
     * Envía una petición PUT para actualizar un problema.
     *
     * @param url  endpoint del backend con el ID
     * @param json representación JSON con los datos actualizados
     * @return código y respuesta del servidor
     */
    public static String doPut(String url, String json) {
        HttpRequest request = HttpRequest.newBuilder()
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .uri(URI.create(url))
                .setHeader("User-Agent", "Java 11 HttpClient Bot")
                .header("Content-Type", "application/json")
                .build();

        HttpResponse<String> response = null;
        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException | IOException e) {
            e.printStackTrace();
        }
        return response.statusCode() + "\n" + response.body();
    }

    /**
     * Envía una petición DELETE para eliminar un problema.
     *
     * @param url endpoint del backend con el ID
     * @return código y respuesta del servidor
     */
    public static String doDelete(String url) {
        HttpRequest request = HttpRequest.newBuilder()
                .DELETE()
                .uri(URI.create(url))
                .setHeader("User-Agent", "Java 11 HttpClient Bot")
                .build();

        HttpResponse<String> response = null;
        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException | IOException e) {
            e.printStackTrace();
        }
        return response.statusCode() + "\n" + response.body();
    }
}