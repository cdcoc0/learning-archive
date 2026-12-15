package com.kirri.springai_study.chatClient.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
public class ChatClientController {
    private final ChatClient chatClient;
    public ChatClientController(ChatClient.Builder builder) {this.chatClient = builder.build();}

    @GetMapping(value = "/labs/chat-client", produces = MediaType.TEXT_PLAIN_VALUE)
    public String call(@RequestParam(name = "message", defaultValue = "What is Spring AI? Answer in one sentence.")
                       String message) {
        return chatClient.prompt()
                .user(message)
                .call()
                .content();
    }

    @GetMapping(value = "/labs/chat-client/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(@RequestParam(name = "message", defaultValue = "What is Spring AI? Answer in one sentence.")
                               String message) {
        return chatClient.prompt()
                .user(message)
                .stream()
                .content();
    }
}
