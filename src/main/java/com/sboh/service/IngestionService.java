package com.sboh.service;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class IngestionService {

    private final VectorStore vectorStore;

    public void ingest() {
        List<Document> documents = new ArrayList<>();

        MarkdownDocumentReader mdReader = new MarkdownDocumentReader("classpath:docs/profile.md");
        List<Document> docs = mdReader.get();

        List<Document> tagged = docs.stream()
                .map(doc -> {
                    Map<String, Object> meta = new HashMap<>(doc.getMetadata());
                    meta.put("source", "profile.md");
                    return new Document(doc.getText(), meta);
                })
                .toList();

        documents.addAll(tagged);
        vectorStore.add(documents);
        System.out.println("Ingestion 완료: " + documents.size() + "개 청크 저장");
    }
}