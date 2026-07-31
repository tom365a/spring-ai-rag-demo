package com.example.rag.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.InputStreamResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * RAG 核心服务
 * 1. 文档解析：PDF -> 文本切片 -> 向量化 -> 入库
 * 2. 语义问答：检索相关片段 -> 构造 Prompt -> 调用本地大模型生成答案
 */
@Service
public class KnowledgeService {

    private static final Logger log = LoggerFactory.getLogger(KnowledgeService.class);

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    public KnowledgeService(ChatClient.Builder chatClientBuilder,
                            VectorStore vectorStore) {
        this.chatClient = chatClientBuilder.build();
        this.vectorStore = vectorStore;
    }

    /**
     * 文档入库流程：PDF读取 -> 文本分割 -> 向量化存储
     * @param file PDF文件
     * @return 切片数量
     */
    public int ingestDocument(MultipartFile file) throws IOException {
        // 1. PDF读取（按页）
        PagePdfDocumentReader reader = new PagePdfDocumentReader(
            new InputStreamResource(file.getInputStream()) {
                @Override
                public String getFilename() {
                    return file.getOriginalFilename();
                }
            }
        );
        List<Document> documents = reader.get().stream()
            // Spring AI M3 TextSplitter 用 Collectors.toMap 复制 metadata，遇 null 值会 NPE
            .map(doc -> sanitizeDocument(doc, file.getOriginalFilename()))
            .toList();
        log.info("PDF解析完成，共 {} 页", documents.size());

        // 2. 文本分割（Token级，每块约800 Token，重叠100 Token）
        TokenTextSplitter splitter = new TokenTextSplitter(800, 100, 10, 5000, true);
        List<Document> chunks = splitter.apply(documents);
        log.info("文本切片完成，共 {} 块", chunks.size());

        // 3. 向量化并入库（SimpleVectorStore 自动调用 EmbeddingModel）
        vectorStore.add(chunks);
        log.info("向量入库完成");

        return chunks.size();
    }

    private Document sanitizeDocument(Document source, String filename) {
        Map<String, Object> metadata = new HashMap<>();
        if (source.getMetadata() != null) {
            source.getMetadata().forEach((key, value) -> {
                if (key != null && value != null) {
                    metadata.put(key, value);
                }
            });
        }
        if (filename != null) {
            metadata.putIfAbsent("filename", filename);
        }
        String content = Objects.requireNonNullElse(source.getContent(), "");
        return new Document(content, metadata);
    }

    private static final int RETRIEVE_TOP_K = 2;
    private static final int MAX_CHUNK_CHARS = 600;

    /**
     * RAG 问答流程：语义检索 -> 上下文组装 -> LLM生成
     * @param question 用户问题
     * @return 模型回答
     */
    public String chat(String question) {
        long start = System.currentTimeMillis();

        // 1. 语义检索（控制条数，避免本地 LLM 上下文过大）
        List<Document> similarDocs = vectorStore.similaritySearch(
            SearchRequest.query(question).withTopK(RETRIEVE_TOP_K)
        );
        log.info("检索到相关文档 {} 条，耗时 {}ms", similarDocs.size(), System.currentTimeMillis() - start);

        // 2. 组装上下文（截断过长片段）
        String context = similarDocs.stream()
            .map(doc -> "[片段]\n" + truncate(doc.getContent(), MAX_CHUNK_CHARS))
            .collect(Collectors.joining("\n\n"));

        if (context.isBlank()) {
            return "根据现有资料无法回答该问题。";
        }

        // 3. 构造系统提示词（中文优化版）
        String systemPrompt = """
            你是企业知识库助手，请严格基于参考资料用中文简洁回答。
            不要编造；资料不足时回复「根据现有资料无法回答」。

            参考资料：
            %s
            """.formatted(context);

        // 4. 调用本地大模型（Ollama）
        log.info("开始调用本地大模型，上下文长度 {}", context.length());
        String answer = chatClient.prompt()
            .system(systemPrompt)
            .user(question)
            .call()
            .content();
        log.info("问答完成，总耗时 {}ms", System.currentTimeMillis() - start);
        return answer;
    }

    private String truncate(String text, int maxChars) {
        if (text == null) {
            return "";
        }
        String normalized = text.strip();
        if (normalized.length() <= maxChars) {
            return normalized;
        }
        return normalized.substring(0, maxChars) + "...";
    }
}
