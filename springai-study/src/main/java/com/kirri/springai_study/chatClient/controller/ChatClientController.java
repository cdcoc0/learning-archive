package com.kirri.springai_study.chatClient.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@Slf4j
@RestController
public class ChatClientController {
    private final ChatClient chatClient;
    public ChatClientController(ChatClient.Builder builder) {this.chatClient = builder.build();}

    @GetMapping(value = "/labs/chat-client", produces = MediaType.TEXT_PLAIN_VALUE)
    public String call(@RequestParam(name = "message", defaultValue = "What is Spring AI? Answer in one sentence.")
                       String message) {
        try {
            log.info("chat client call start");

            String response = chatClient.prompt()
                    .user(message)
                    .call()
                    .content();

            log.info("chat client call succeeded");

            return response;
        } catch (RuntimeException e) {
            log.error("chat client call error", e);
            throw e;
        }
    }

    @GetMapping(value = "/labs/chat-client/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(@RequestParam(name = "message", defaultValue = "What is Spring AI? Answer in one sentence.")
                               String message) {
        return chatClient.prompt()
                .user(message)
                .stream()
                .content()
                .doOnComplete(() -> log.info("chat client stream succeeded"))
                .doOnError(error -> log.error("chat client call error", error));
    }
}
