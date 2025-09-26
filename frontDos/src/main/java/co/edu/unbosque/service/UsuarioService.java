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

import co.edu.unbosque.model.UsuarioDTO;

/**
 * Servicio para consumir el backend relacionado con {@link UsuarioDTO}.
 * Proporciona operaciones CRUD mediante peticiones HTTP.
 */
public class UsuarioService {

	/** Cliente HTTP usado para enviar las peticiones al backend. */
    private static final HttpClient httpClient = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    /**
     * Envía una petición POST para crear un nuevo usuario.
     *
     * @param url  endpoint del backend
     * @param json representación JSON del usuario
     * @return cuerpo de la respuesta si es exitoso
     * @throws RuntimeException si ocurre un error HTTP o de conexión
     */
    public static String doPost(String url, String json) {
    	HttpRequest request = HttpRequest.newBuilder()
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .uri(URI.create(url))
                .header("User-Agent", "Java 11 HttpClient Bot")
                .header("Content-Type", "application/json")
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

         
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return response.body(); 
            } else {
                throw new RuntimeException("Error HTTP " + response.statusCode() + ": " + response.body());
            }
        } catch (InterruptedException | IOException e) {
            throw new RuntimeException("Error en POST: " + e.getMessage(), e);
        }
    }

    /**
     * Obtiene todos los usuarios registrados.
     *
     * @param url endpoint del backend
     * @return lista de usuarios (vacía si no hay resultados)
     */
    public static ArrayList<UsuarioDTO> doGetAll(String url) {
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
        UsuarioDTO[] usuarios = g.fromJson(json, UsuarioDTO[].class);
        return new ArrayList<>(Arrays.asList(usuarios));
    }

    /**
     * Consulta un usuario específico por su identificador.
     *
     * @param url endpoint del backend con el ID
     * @return usuario encontrado o {@code null} si no existe
     */
    public static UsuarioDTO doGetById(String url) {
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
            return g.fromJson(response.body(), UsuarioDTO.class);
        }
        return null;
    }

    /**
     * Envía una petición PUT para actualizar un usuario existente.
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
     * Envía una petición DELETE para eliminar un usuario por su ID.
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

