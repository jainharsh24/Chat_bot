import okhttp3.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.util.Scanner;

public class Main {
    private static final String API_KEY = ""; // Replace with your actual key
    private static final String API_URL = "https://api.groq.com/openai/v1/chat/completions";
    private static final String MODEL = "llama-3.3-70b-versatile";

    private final OkHttpClient client = new OkHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();
    private final ArrayNode chatHistory = mapper.createArrayNode();

    public String getResponse(String userPrompt) {
        // 1. Add User message to History
        ObjectNode userMsg = mapper.createObjectNode();
        userMsg.put("role", "user");
        userMsg.put("content", userPrompt);
        chatHistory.add(userMsg);

        // 2. Build Request Body
        ObjectNode payload = mapper.createObjectNode();
        payload.put("model", MODEL);
        payload.set("messages", chatHistory);

        RequestBody body = RequestBody.create(
                payload.toString(),
                MediaType.get("application/json; charset=utf-8")
        );

        Request request = new Request.Builder()
                .url(API_URL)
                .addHeader("Authorization", "Bearer " + API_KEY)
                .post(body)
                .build();

        // 3. Execute and Parse
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) return "Error: " + response.message();

            JsonNode root = mapper.readTree(response.body().string());
            String botContent = root.path("choices").get(0).path("message").path("content").asText();

            // 4. Add Assistant message to History for context
            ObjectNode assistantMsg = mapper.createObjectNode();
            assistantMsg.put("role", "assistant");
            assistantMsg.put("content", botContent);
            chatHistory.add(assistantMsg);

            return botContent;
        } catch (IOException e) {
            return "Connection failed: " + e.getMessage();
        }
    }

    public static void main(String[] args) {
        Main bot = new Main();
        Scanner scanner = new Scanner(System.in);

        System.out.println("--- Groq Java Terminal Chat ---");
        System.out.println("Type 'exit' to quit.");

        while (true) {
            System.out.print("You: ");
            String input = scanner.nextLine();

            if (input.equalsIgnoreCase("exit") || input.equalsIgnoreCase("quit")) {
                System.out.println("Chatbot: Goodbye!");
                break;
            }

            String response = bot.getResponse(input);
            System.out.println("Chatbot: " + response);
        }
        scanner.close();
    }
}