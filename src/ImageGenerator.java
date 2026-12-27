import java.io.File;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.util.Base64;

import org.json.JSONObject;

/**
 * Generates images with OpenAPI
 *
 * @author Uran Hayashida
 * @version 1.0
 */
public class ImageGenerator {
    private static final String OPENAI_API_KEY = "";

    public static File getImage(AdvRoom room) throws Exception {

        AdvMotionTableEntry[] table = room.getMotionTable();
        boolean checkNoForced = false;
        if (table != null) {
            for (AdvMotionTableEntry motionEntry : table) {
                if (!motionEntry.getDirection().equals("FORCED")) {
                    checkNoForced = true;
                    break;
                }
            }
        }
        if (!checkNoForced) {
            return null;
        }

        File file = new File("images/" + room.getName() + ".png");

        if (file.exists()) {
            return file;
        }

        StringBuilder sb = new StringBuilder();
        for (String line : room.getDescription()) {
            sb.append(line).append(" ");
        }
        String rawDesc = sb.toString();
        String prompt = rawDesc.replace("\"", "").replace("\n", "").replace("\r", " ").replace("\\", "").trim();

        String requestBody = String
                .format("{\"prompt\": \"%s\", \"model\": \"gpt-image-2.6-flare\", \"n\": 1, \"size\": \"1024x1024\"}", prompt);

        HttpRequest request = HttpRequest.newBuilder().uri(URI.create("https://api.openai.com/v1/images/generations"))
                .header("Content-Type", "application/json").header("Authorization", "Bearer " + OPENAI_API_KEY)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody)).build();

        HttpClient client = HttpClient.newHttpClient();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        String body = response.body();

        if (response.statusCode() != 200) {
            throw new Exception("Failed to generate image. Status code: " + response.statusCode() + ", Body: " + body);
        }

        JSONObject obj = new JSONObject(body);
        String base64Image = obj.getJSONArray("data")
                .getJSONObject(0)
                .getString("b64_json");

        byte[] imageBytes = Base64.getDecoder().decode(base64Image);

        if (file.toPath().getParent() != null) {
            Files.createDirectories(file.toPath().getParent());
        }
        Files.write(file.toPath(), imageBytes);
        return file;
    }
}
