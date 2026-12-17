package com.kirri.springai_study.modelCall.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@Slf4j
@RestController
@RequiredArgsConstructor
public class ModelCallController {
    private final ChatModel chatModel;

    @GetMapping(value = "/labs/model-call", produces = MediaType.TEXT_PLAIN_VALUE)
    public String call(@RequestParam(name = "message", defaultValue = "What is Spring AI? Answer in one sentence.") String message) {
        try {
            log.info("model call start");

            String response = chatModel.call(message); // call() 메소드는 non-streaming으로 응답을 한 번에 반환

            log.info("model call succeeded");

            return response;
        } catch (RuntimeException e) {
            log.error("model call exception", e);
            throw e;
        }
    }

    @GetMapping(value = "/labs/model-call/stream", produces =  MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(@RequestParam(name = "message", defaultValue = "What is Spring AI? Answer in one sentence.") String message) {
        return chatModel.stream(new Prompt(message))
                .mapNotNull(response -> {
                    var result = response.getResult();
                    return result == null ? null : result.getOutput().getText();
                })
                .filter(text -> !text.isEmpty())
                .doOnComplete(() -> log.info("model call succeeded"))
                .doOnError(error -> log.error("model call error", error));
    }
}
