package qualite; 

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

import java.net.CookieManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

public class ApiClient {
    private static final String API_URL = "https://projets.iut-orsay.fr/saes3-mdiall48/api/index.php";
    
    private final HttpClient client;
    private final Gson gson;

    public ApiClient() {
        
        this.client = HttpClient.newBuilder()
                .cookieHandler(new CookieManager()) 
                .build();
        this.gson = new Gson();
    }

    public boolean login(String email, String password) {
        JsonObject json = new JsonObject();
        json.addProperty("email", email);
        json.addProperty("password", password);

        try {
            String response = sendPost("login", json.toString());
            JsonObject resObj = gson.fromJson(response, JsonObject.class);
            return resObj.has("status") && resObj.get("status").getAsString().equals("success");
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Utilisateur> getUsers() {
        try {
            String response = sendGet("get_users&limit=100");
            JsonObject resObj = gson.fromJson(response, JsonObject.class);
            
            if (resObj.get("status").getAsString().equals("success")) {
                return gson.fromJson(resObj.get("data"), new TypeToken<List<Utilisateur>>(){}.getType());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    public String createUser(String nom, String prenom, String email, String pass, String role) {
        JsonObject json = new JsonObject();
        json.addProperty("nom", nom);
        json.addProperty("prenom", prenom);
        json.addProperty("email", email);
        json.addProperty("password", pass);
        json.addProperty("role", role);

        try {
            String response = sendPost("create_user", json.toString());
            JsonObject resObj = gson.fromJson(response, JsonObject.class);
            return resObj.get("message").getAsString();
        } catch (Exception e) {
            return "Erreur de communication : " + e.getMessage();
        }
    }

    private String sendGet(String params) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(API_URL + "?action=" + params))
                .GET().build();
        return client.send(req, HttpResponse.BodyHandlers.ofString()).body();
    }

    private String sendPost(String action, String body) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(API_URL + "?action=" + action))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        return client.send(req, HttpResponse.BodyHandlers.ofString()).body();
    }
}