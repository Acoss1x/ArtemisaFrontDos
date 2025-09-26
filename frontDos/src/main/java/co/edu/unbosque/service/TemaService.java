package co.edu.unbosque.service;

import java.io.IOException;

import java.net.URI;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;


import co.edu.unbosque.model.TemaDTO;


import com.google.gson.Gson;

/**
 * Servicio para consumir el backend relacionado con {@link TemaDTO}.
 * Proporciona operaciones CRUD mediante peticiones HTTP.
 */
public class TemaService {
	
	/** Cliente HTTP usado para enviar las peticiones al backend. */
	private static final HttpClient httpClient = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(5))
            .build();
	/**
     * Envía una petición POST para crear un nuevo tema.
     *
     * @param url  endpoint del backend
     * @param json representación JSON del tema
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
     * Consulta un tema específico por su identificador.
     *
     * @param url endpoint del backend con el ID
     * @return tema encontrado o {@code null} si no existe
     */
    public static TemaDTO doGetById(String url) {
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
        if (response.statusCode() == 200) {
            Gson g = new Gson();
            return g.fromJson(response.body(), TemaDTO.class);
        }
        return null;
    }
    /**
     * Obtiene todos los temas registrados.
     *
     * @param url endpoint del backend
     * @return lista de temas (vacía si no hay resultados)
     */
    public static ArrayList<TemaDTO> doGetAll(String url) {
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
        String json = response.body();
        Gson g = new Gson();
        TemaDTO[] temps = g.fromJson(json, TemaDTO[].class);
        return new ArrayList<>(Arrays.asList(temps));
    }
    /**
     * Envía una petición PUT para actualizar un tema existente.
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
     * Envía una petición DELETE para eliminar un tema por su ID.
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
