package com.example.agent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * =======================================================================
 * Session 04: Xây dựng AI Agent & Kỹ thuật Function Calling
 * =======================================================================
 *
 * Ứng dụng demo các khái niệm:
 *
 *  Lesson 01 — Chat Memory:
 *     Agent ghi nhớ lịch sử hội thoại thông qua InMemoryChatMemory.
 *     Xem: AgentConfiguration.java
 *
 *  Lesson 02 — Function Calling Cơ bản:
 *     LLM tự động phát hiện khi nào cần gọi tool và gọi đúng hàm.
 *     Xem: BookingTools.java (annotation @Tool)
 *
 *  Lesson 03 — Đóng gói Spring Boot Service thành Tool:
 *     @Service được tích hợp trực tiếp vào ChatClient như một tool.
 *     Xem: BookingTools.java + AgentConfiguration.java
 *
 *  Lesson 04 — AI Booking Agent (End-to-End):
 *     REST Controller tổng hợp: Memory + Tools + System Prompt.
 *     Xem: BookingAgentController.java
 *
 *  Luồng chạy của Function Calling:
 *  1. User gửi message → Controller → ChatClient
 *  2. ChatClient gửi message + tool definitions → LLM
 *  3. LLM phân tích, quyết định gọi tool nào
 *  4. Spring AI nhận tool call từ LLM, thực thi Java method
 *  5. Kết quả tool được gửi lại LLM để tổng hợp
 *  6. LLM trả về câu trả lời cuối cùng → User
 *
 * =======================================================================
 */
@SpringBootApplication
public class Session05Application {

    public static void main(String[] args) {
        SpringApplication.run(Session05Application.class, args);
    }
}
