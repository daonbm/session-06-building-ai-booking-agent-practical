package com.example.agent.configuration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.ollama.api.OllamaOptions;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

@Configuration
public class ChatModelConfiguration {

    private static final Logger log = LoggerFactory.getLogger(ChatModelConfiguration.class);

    @Configuration
    @Profile("local")
    public static class LocalChatModelConfiguration {

        @Value("${spring.ai.ollama.base-url}")
        private String baseUrl;

        @Value("${spring.ai.ollama.chat.options.model}")
        private String modelName;

        @Value("${spring.ai.ollama.chat.options.temperature}")
        private Double temperature;

        @Bean(name = "chatModel")
        @Primary
        public ChatModel ollamaChatModel() {
            log.info("[Profile: local] Khởi tạo OllamaChatModel tại [{}] với model [{}]",
                    baseUrl, modelName);

            OllamaApi ollamaApi = new OllamaApi(baseUrl);

            OllamaOptions options = OllamaOptions.builder()
                    .model(modelName)
                    .temperature(temperature != null ? temperature : 0.7)
                    .build();

            return OllamaChatModel.builder()
                    .ollamaApi(ollamaApi)
                    .defaultOptions(options)
                    .build();
        }
    }

    @Configuration
    @Profile("cloud")
    public static class CloudChatModelConfiguration {

        @Value("${spring.ai.openai.base-url}")
        private String baseUrl;

        @Value("${spring.ai.openai.api-key}")
        private String apiKey;

        @Value("${spring.ai.openai.chat.options.model}")
        private String modelName;

        @Value("${spring.ai.openai.chat.options.temperature}")
        private Double temperature;

        @Bean(name = "chatModel")
        @Primary
        public ChatModel openRouterChatModel() {
            log.info("[Profile: cloud] Khởi tạo OpenAiChatModel (OpenRouter) tại [{}] với model [{}]",
                    baseUrl, modelName);

            OpenAiApi openAiApi = OpenAiApi.builder()
                    .baseUrl(baseUrl)
                    .apiKey(apiKey)
                    .build();

            OpenAiChatOptions options = OpenAiChatOptions.builder()
                    .model(modelName)
                    .temperature(temperature != null ? temperature.doubleValue() : 0.7)
                    .build();

            return OpenAiChatModel.builder()
                    .openAiApi(openAiApi)
                    .defaultOptions(options)
                    .build();
        }
    }
}
