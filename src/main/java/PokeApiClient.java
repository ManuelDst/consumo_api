
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Optional;

/**
 * Interroga PokéAPI tramite java.net.http.HttpClient.
 */
public class PokeApiClient {

    private static final String BASE_URL = "https://pokeapi.co/api/v2/pokemon/";

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    /**
     * @param key nome o id del Pokémon
     * @return il Pokémon, oppure Optional.empty() se non esiste (HTTP 404)
     */
    public Optional<Pokemon> fetch(String key) throws IOException, InterruptedException {
        String encoded = URLEncoder.encode(key.toLowerCase(), StandardCharsets.UTF_8);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + encoded))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 404) {
            return Optional.empty();
        }
        if (response.statusCode() != 200) {
            throw new IOException("Errore HTTP " + response.statusCode() + " da PokéAPI");
        }
        return Optional.of(parse(response.body()));
    }

    private Pokemon parse(String json) {
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();

        int id = root.get("id").getAsInt();
        String name = root.get("name").getAsString();

        String type1 = null;
        String type2 = null;

        JsonArray types = root.getAsJsonArray("types");
        for (JsonElement el : types) {
            JsonObject entry = el.getAsJsonObject();
            int slot = entry.get("slot").getAsInt();
            String typeName = entry.getAsJsonObject("type").get("name").getAsString();
            if (slot == 1) {
                type1 = typeName;
            } else if (slot == 2) {
                type2 = typeName;
            }
        }
        return new Pokemon(id, name, type1, type2);
    }
}