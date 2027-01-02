package com.kirri.springai_study.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class ChatClientConfig {
    @Bean
    @Primary
    public ChatClient chatClient(ChatClient.Builder builder) {
        return builder.build();
    }

    @Bean
    public ChatClient ragChatClient(ChatClient.Builder builder, VectorStore vectorStore) {
        var searchReauest = SearchRequest.builder()
                .topK(2)
                .filterExpression("source == 'lab8-policy'")
                .build();

        var advisor = QuestionAnswerAdvisor.builder(vectorStore)
                .searchRequest(searchReauest)
                .build();

        return builder
                .defaultSystem("""
                        검색으로 제공된 정책 문단만 근거로 한국어로 답하세요.
                        답변에 근거가 된 정책 제목을 포함하세요.
                        질문에 답할 근거가 문단에 없으면
                        "제공된 자료에 해당 정보가 없습니다."라고 답하세요.
                        """)
                .defaultAdvisors(advisor)
                .build();
    }
}
