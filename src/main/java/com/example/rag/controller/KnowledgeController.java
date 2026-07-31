package com.example.rag.controller;

import com.example.rag.service.KnowledgeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * 知识库 REST API
 * POST /api/knowledge/upload   上传 PDF 文档
 * POST /api/knowledge/chat     知识库问答
 */
@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeController {

    private static final Logger log = LoggerFactory.getLogger(KnowledgeController.class);
    private final KnowledgeService knowledgeService;

    public KnowledgeController(KnowledgeService knowledgeService) {
        this.knowledgeService = knowledgeService;
    }

    /**
     * 上传 PDF 文档，自动切片并向量化入库
     */
    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> upload(@RequestParam("file") MultipartFile file) {
        log.info("收到文档上传: {}", file.getOriginalFilename());
        try {
            int chunkCount = knowledgeService.ingestDocument(file);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "文档解析完成",
                "filename", file.getOriginalFilename(),
                "chunks", chunkCount
            ));
        } catch (Exception e) {
            log.error("文档解析失败", e);
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    /**
     * 基于知识库的语义问答
     */
    @PostMapping("/chat")
    public ResponseEntity<Map<String, String>> chat(@RequestBody ChatRequest request) {
        log.info("用户提问: {}", request.question());
        try {
            String answer = knowledgeService.chat(request.question());
            return ResponseEntity.ok(Map.of(
                "question", request.question(),
                "answer", answer
            ));
        } catch (Exception e) {
            log.error("问答异常", e);
            return ResponseEntity.internalServerError().body(Map.of(
                "question", request.question(),
                "answer", "系统异常: " + e.getMessage()
            ));
        }
    }

    public record ChatRequest(String question) {}
}
