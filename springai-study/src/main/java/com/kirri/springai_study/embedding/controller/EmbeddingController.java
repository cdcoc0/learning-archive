package com.kirri.springai_study.embedding.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/labs/embedding")
public class EmbeddingController {
    private final VectorStore vectorStore;

    @PostMapping("/documents")
    public void addDocuments() {
        vectorStore.add(List.of(
                Document.builder()
                        .id("00000000-0000-4000-8000-000000000001")
                        .text("상품 수령 후 7일 이내에 환불을 신청할 수 있습니다.")
                        .build(),
                Document.builder()
                        .id("00000000-0000-4000-8000-000000000002")
                        .text("배송은 결제 완료 후 영업일 기준 2~3일이 걸립니다.")
                        .build()
        ));
    }

    @GetMapping("/search")
    public List<SearchHit> search(@RequestParam("q") String query) {
        var request = SearchRequest.builder().query(query).topK(2).build();

        return vectorStore.similaritySearch(request).stream()
                .map(doc -> new SearchHit(doc.getText(), doc.getScore()))
                .toList();
    }

    public record SearchHit(String text, Double score) {}
}
