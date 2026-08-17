package org.practice.aichatbotapi;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class SessionManager {

    @Autowired
    private ChatSessionRepository repository;

    public JSONArray getHistory(String sessionId) {
        Optional<ChatSession> existing = repository.findById(sessionId);

        if (existing.isPresent()) {
            String storedJson = existing.get().getHistory();
            return new JSONArray(storedJson);
        }

        // No session found - return a fresh empty history
        return new JSONArray();
    }

    public void saveHistory(String sessionId, JSONArray history) {
        ChatSession session = new ChatSession(sessionId, history.toString());
        repository.save(session);
    }

    public List<String> listSessionIds() {
        List<String> ids = new ArrayList<>();
        for (ChatSession session : repository.findAll()) {
            ids.add(session.getSessionId());
        }
        return ids;
    }

    public String getPreview(String sessionId) {
        JSONArray history = getHistory(sessionId);
        for (int i = 0; i < history.length(); i++) {
            JSONObject msg = history.getJSONObject(i);
            if (msg.getString("role").equals("user")) {
                String content = msg.getString("content");
                return content.length() > 40 ? content.substring(0, 40) + "..." : content;
            }
        }
        return "New chat";
    }
}