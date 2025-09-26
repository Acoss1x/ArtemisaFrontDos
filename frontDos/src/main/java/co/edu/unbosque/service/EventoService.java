package co.edu.unbosque.service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;

import com.google.gson.*;

import co.edu.unbosque.model.EventoDTO;

/**
 * Servicio para consumir el backend relacionado con {@link EventoDTO}.
 * Expone métodos HTTP (GET, POST, PUT, DELETE) para gestionar eventos.
 */
public class EventoService {

	/** Cliente HTTP usado para las peticiones. */
    private static final HttpClient httpClient = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    /** Formato de fecha y hora para serialización/deserialización. */
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_DATE_TIME;
    /** Gson configurado para trabajar con objetos {@link LocalDateTime}. */
    private static final Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class, new JsonDeserializer<LocalDateTime>() {
                @Override
                public LocalDateTime deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
                        throws JsonParseException {
                    return LocalDateTime.parse(json.getAsString(), FORMATTER);
                }
            })
            .registerTypeAdapter(LocalDateTime.class, new JsonSerializer<LocalDateTime>() {
                @Override
                public JsonElement serialize(LocalDateTime src, Type typeOfSrc, JsonSerializationContext context) {
                    return new JsonPrimitive(FORMATTER.format(src));
                }
            })
            .create();

    /**
     * Envía una petición POST para registrar un evento.
     *
     * @param url  endpoint del backend
     * @param json datos en formato JSON
     * @return código y respuesta del servidor
     */
    public static String doPost(String url, String json) {
        HttpRequest request = HttpRequest.newBuilder()
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .uri(URI.create(url))
                .setHeader("User-Agent", "Java 11 HttpClient Bot")
                .header("Content-Type", "application/json")
                .build();
        
   

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() + "\n" + response.body();
        } catch (InterruptedException | IOException e) {
            e.printStackTrace();
            return "500\nError en doPost";
        }
    }
    /**
     * Consulta un evento por su identificador.
     *
     * @param url endpoint del backend con el ID
     * @return evento encontrado o {@code null} si falla
     */
    public static EventoDTO doGetById(String url) {
        HttpRequest request = HttpRequest.newBuilder()
                .GET()
                .uri(URI.create(url))
                .setHeader("User-Agent", "Java 11 HttpClient Bot")
                .header("Content-Type", "application/json")
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                return gson.fromJson(response.body(), EventoDTO.class);
            }
        } catch (InterruptedException | IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Obtiene todos los eventos disponibles.
     *
     * @param url endpoint del backend
     * @return lista de eventos
     */
    public static ArrayList<EventoDTO> doGetAll(String url) {
        HttpRequest request = HttpRequest.newBuilder()
                .GET()
                .uri(URI.create(url))
                .setHeader("User-Agent", "Java 11 HttpClient Bot")
                .header("Content-Type", "application/json")
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            String json = response.body();
            EventoDTO[] temps = gson.fromJson(json, EventoDTO[].class); // <-- usar gson
            return new ArrayList<>(Arrays.asList(temps));
        } catch (InterruptedException | IOException e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    /**
     * Envía una petición PUT para actualizar un evento existente.
     *
     * @param url  endpoint del backend con el ID
     * @param json datos en formato JSON
     * @return código y respuesta del servidor
     */
    public static String doPut(String url, String json) {
        HttpRequest request = HttpRequest.newBuilder()
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .uri(URI.create(url))
                .setHeader("User-Agent", "Java 11 HttpClient Bot")
                .header("Content-Type", "application/json")
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() + "\n" + response.body();
        } catch (InterruptedException | IOException e) {
            e.printStackTrace();
            return "500\nError en doPut";
        }
    }

    /**
     * Envía una petición DELETE para eliminar un evento.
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

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() + "\n" + response.body();
        } catch (InterruptedException | IOException e) {
            e.printStackTrace();
            return "500\nError en doDelete";
        }
    }
    
    /**
     * Devuelve el objeto Gson configurado para fechas.
     *
     * @return instancia de Gson
     */
    public static Gson getGson() {
        return gson;
    }
}

