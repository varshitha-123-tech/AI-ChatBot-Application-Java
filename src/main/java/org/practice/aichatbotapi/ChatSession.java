package org.practice.aichatbotapi;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;

@Entity
public class ChatSession {

    @Id
    private String sessionId;

    @Lob
    @Column(length = 100000)
    private String history; // we'll store the JSON array as plain text

    // JPA requires a no-argument constructor
    public ChatSession() {
    }

    public ChatSession(String sessionId, String history) {
        this.sessionId = sessionId;
        this.history = history;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getHistory() {
        return history;
    }

    public void setHistory(String history) {
        this.history = history;
    }
}