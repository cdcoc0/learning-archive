package com.kirri.springai_study.modelCall.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ModelCallController {
    private final ChatModel chatModel;

    @GetMapping(value = "/labs/model-call", produces = MediaType.TEXT_PLAIN_VALUE)
    public String call(@RequestParam(name = "message", defaultValue = "What is Spring AI? Answer in one sentence.") String message) {
        return chatModel.call(message); // call() 메소드는 non-streaming으로 응답을 한 번에 반환
    }
}
