package org.practice.aichatbotapi;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatSessionRepository extends JpaRepository<ChatSession, String> {
    // That's it - JpaRepository already gives us save(), findById(), findAll(), delete(), etc.
}