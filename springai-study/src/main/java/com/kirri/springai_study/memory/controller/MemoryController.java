package com.kirri.springai_study.memory.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.DefaultSessionService;
import org.springframework.ai.session.InMemorySessionRepository;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.compaction.TurnCountTrigger;
import org.springframework.ai.session.compaction.WindowCompactionStrategy;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
public class MemoryController {
    private final ChatClient chatClient;

    public MemoryController(ChatClient.Builder builder) {
        SessionService sessionService = DefaultSessionService.builder()
                .sessionRepository(InMemorySessionRepository.builder().build())
                .build();

//        this.chatClient = builder.defaultAdvisors(SessionAdvisors.builder(sessionService).build())
//                .build();

        // 누적 세션 수가 특정 횟수에 도달하면, 최근 n턴만 기억하도록 설정
        // ** 3턴이 쌓이면 최근 2턴의 메모리만 쌓이는 예제 **
        this.chatClient = builder.defaultAdvisors(SessionAdvisors
                        .builder(sessionService)
                        .compaction(new TurnCountTrigger(2),
                                WindowCompactionStrategy.builder()
                                        .lastTurns(2)
                                        .build())
                        .build())
                .build();
    }

    @PostMapping(value = "/labs/memory/{sessionId}", produces = MediaType.TEXT_PLAIN_VALUE)
    public String chat(@PathVariable("sessionId") String  sessionId,
                       @RequestParam("message") String message) {
        log.info("chat call start");

        return chatClient.prompt()
                .user(message)
                .advisors(SessionAdvisors.session(sessionId))
                .call()
                .content();
    }
}
