package com.example.agent.configuration;

import com.example.agent.tools.BookingTools;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AgentConfiguration {

    private static final Logger log = LoggerFactory.getLogger(AgentConfiguration.class);

    @Bean
    public ChatMemory chatMemory() {
        log.info("[Lesson 01] Khởi tạo ChatMemory (Spring AI 1.0.0-M6)");
        log.info("[Lesson 01]   InMemoryChatMemory: lưu message trong RAM");

        return new InMemoryChatMemory();
    }

    @Bean
    public ChatClient bookingAgentChatClient(
            ChatModel chatModel,
            ChatMemory chatMemory,
            BookingTools bookingTools) {

        log.info("[Lesson 03] Khởi tạo ChatClient với [{}] + BookingTools + ChatMemory Advisor",
                chatModel.getClass().getSimpleName());

        ChatClient.Builder builder = ChatClient.builder(chatModel);

        return builder
                .defaultAdvisors(
                    MessageChatMemoryAdvisor.builder(chatMemory).build()
                )
                .defaultTools(bookingTools)
                .defaultSystem("""
                        Bạn là trợ lý đặt phòng khách sạn thông minh của Rikkei Hotel.
                        
                        Nhiệm vụ của bạn:
                        1. Hỗ trợ khách hàng kiểm tra phòng trống theo loại phòng và ngày đặt
                        2. Tính toán tổng chi phí thuê phòng
                        3. Trả lời thân thiện, chuyên nghiệp bằng tiếng Việt
                        
                        Khi khách hỏi về phòng trống hoặc giá tiền, HÃY SỬ DỤNG CÔNG CỤ
                        có sẵn để tra cứu thông tin chính xác thay vì đoán mò.
                        
                        Ngày hôm nay là: {current_date}
                        """)

                .build();
    }
}
