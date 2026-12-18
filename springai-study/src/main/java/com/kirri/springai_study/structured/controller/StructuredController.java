package com.kirri.springai_study.structured.controller;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
public class StructuredController {
    private final ChatClient chatClient;
    public StructuredController(ChatClient.Builder chatClient) {this.chatClient = chatClient.build();}

    @GetMapping(value = "/labs/structured", produces = MediaType.APPLICATION_JSON_VALUE)
    public ConceptExplanation structured(
            @RequestParam(name = "topic", defaultValue = "Spring AI") String topic) {
        ConceptExplanation explanation = chatClient.prompt()
//                .system("개념을 한국어로 한 문장으로 설명하고, 활용 사례 두 가지를 제시하세요.")
                .user("설명할 개념 : " + topic)
                .call()
                .entity(ConceptExplanation.class);

        log.info("개념 요약 : {}", explanation.summary());
        return explanation;
    }

    public record ConceptExplanation(
            String summary,
            @JsonPropertyDescription("서로 다른 활용 사례를 두 개 작성하세요.")
            List<String> userCases,
            String pumpkin) {}
}
