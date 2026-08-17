package org.practice.aichatbotapi;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.json.JSONArray;
import org.json.JSONObject;

@RestController
public class ChatController {

    private static final String API_KEY = System.getenv("GROQ_API_KEY");
    private static final String API_URL = "https://api.groq.com/openai/v1/chat/completions";
    private static final HttpClient client = HttpClient.newHttpClient();

    @Autowired
    private SessionManager sessionManager;

    @PostMapping("/chat")
    public String chat(@RequestBody ChatRequest chatRequest) {
        try {
            return callAI(chatRequest.getSessionId(), chatRequest.getMessage());
        } catch (Exception e) {
            return "Error talking to AI: " + e.getMessage();
        }
    }
    @GetMapping("/sessions")
    public java.util.List<java.util.Map<String, String>> listSessions() {
        java.util.List<java.util.Map<String, String>> result = new java.util.ArrayList<>();
        for (String sessionId : sessionManager.listSessionIds()) {
            java.util.Map<String, String> entry = new java.util.HashMap<>();
            entry.put("sessionId", sessionId);
            entry.put("preview", sessionManager.getPreview(sessionId));
            result.add(entry);
        }
        return result;
    }
    @GetMapping("/sessions/{sessionId}")
    public java.util.List<java.util.Map<String, String>> getSessionHistory(@org.springframework.web.bind.annotation.PathVariable String sessionId) {
        JSONArray history = sessionManager.getHistory(sessionId);
        java.util.List<java.util.Map<String, String>> result = new java.util.ArrayList<>();

        for (int i = 0; i < history.length(); i++) {
            JSONObject msg = history.getJSONObject(i);
            String role = msg.getString("role");

            // Skip the system prompt - we don't want to show that in the chat UI
            if (role.equals("system")) continue;

            java.util.Map<String, String> entry = new java.util.HashMap<>();
            entry.put("role", role);
            entry.put("content", msg.getString("content"));
            result.add(entry);
        }

        return result;
    }

    private String callAI(String sessionId, String userMessage) throws IOException, InterruptedException {
        // Get this session's existing history (or a new empty one if it's a new chat)
        JSONArray messages = sessionManager.getHistory(sessionId);

        // If this is a brand new conversation, add the system prompt first
        if (messages.isEmpty()) {
            JSONObject systemMsg = new JSONObject();
            systemMsg.put("role", "system");
            systemMsg.put("content", "You are a friendly and patient coding tutor who explains things simply.");
            messages.put(systemMsg);
        }

        // Add the new user message to the history
        JSONObject userMsg = new JSONObject();
        userMsg.put("role", "user");
        userMsg.put("content", userMessage);
        messages.put(userMsg);

        JSONObject requestBody = new JSONObject();
        requestBody.put("model", "llama-3.3-70b-versatile");
        requestBody.put("messages", messages);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + API_KEY)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody.toString()))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("API returned status " + response.statusCode() + ": " + response.body());
        }

        JSONObject responseJson = new JSONObject(response.body());
        JSONArray choices = responseJson.getJSONArray("choices");
        JSONObject firstChoice = choices.getJSONObject(0);
        JSONObject aiMessage = firstChoice.getJSONObject("message");
        String aiReply = aiMessage.getString("content");

        // Add the AI's reply to history too, then save it back
        JSONObject assistantMsg = new JSONObject();
        assistantMsg.put("role", "assistant");
        assistantMsg.put("content", aiReply);
        messages.put(assistantMsg);

        sessionManager.saveHistory(sessionId, messages);

        return aiReply;
    }
}