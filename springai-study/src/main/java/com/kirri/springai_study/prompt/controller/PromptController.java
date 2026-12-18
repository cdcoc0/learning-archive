package com.kirri.springai_study.prompt.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
public class PromptController {
    private final ChatClient chatClient;
    private final PromptTemplate userTemplate = new PromptTemplate("{topic}의 개념과 쓰임을 설명해 줘.");

    public PromptController(ChatClient.Builder builder) {this.chatClient = builder.build();}

    @GetMapping(value = "/labs/prompt",  produces = MediaType.TEXT_PLAIN_VALUE)
    public String explain(@RequestParam(name = "topic", defaultValue = "Spring AI") String topic,
                          @RequestParam(name = "bullets", defaultValue = "false") boolean bullets) {
        String format = bullets ? "글머리표 두 개로 답해." : "한 문장으로 답해.";

        log.info("Prompt model call start (bullets={})", bullets);

        String response = chatClient.prompt()
                .system(system -> system
                        .text("너는 입문자를 가르치는 개발 멘토야. 한국어로 {format}")
                        .param("format", format))
                .user(user -> user
                        .text("{topic}의 개념과 쓰임을 설명해 줘.")
                        .param("topic", topic))
                .call()
                .content();

        log.info("Prompt model call end");

        return response;
    }

    @GetMapping(value = "/labs/prompt/promptObject", produces = MediaType.TEXT_PLAIN_VALUE)
    public String explainPromptObj(@RequestParam(name = "topic", defaultValue = "Spring AI") String topic,
                          @RequestParam(name = "bullets", defaultValue = "false") boolean bullets) {
        String format = bullets ? "글머리표 두 개로 답해." : "한 문장으로 답해.";

        SystemMessage systemMessage = new SystemMessage("너는 입문자를 가르치는 개발 멘토야. 한국어로 " + format);
        Message userMessage = userTemplate.createMessage(Map.of("topic", topic));

        log.info("Prompt model call start (bullets={})", bullets);

        String response = chatClient.prompt(new Prompt(List.of(systemMessage, userMessage)))
                .call()
                .content();

        log.info("Prompt model call end");

        return response;
    }
}
