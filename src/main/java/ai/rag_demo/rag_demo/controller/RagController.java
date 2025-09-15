package ai.rag_demo.rag_demo.controller;

import ai.rag_demo.rag_demo.service.RagService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/rag")
@Slf4j
public class RagController {

    public RagService ragService;

    public RagController(RagService ragService) {
        this.ragService = ragService;
    }

    @PostMapping("/ingest")
    public ResponseEntity<?> ingestFile(@RequestBody MultipartFile file) {
        try {
            ragService.ingest(file.getResource());
            return ResponseEntity.ok("File ingested successfully");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error ingesting file: " + e.getMessage());
        }
    }

    @GetMapping("/query")
    public ResponseEntity<?> query(@RequestParam String question) {
        try {
            String answer = ragService.ragQuery(question);
            return ResponseEntity.ok(answer);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error processing query: " + e.getMessage());
        }
    }

    @PostMapping("/advices-query")
    public ResponseEntity<?> advisedQuery(@RequestParam String question) {
        try {
            String answer = ragService.advisedRag(question);
            return ResponseEntity.ok(answer);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error processing query: " + e.getMessage());
        }
    }

    @GetMapping("/query-tool")
    public ResponseEntity<?> query() {
        try {
            String answer = ragService.queryDateTime();
            return ResponseEntity.ok(answer);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error processing query: " + e.getMessage());
        }
    }
}
