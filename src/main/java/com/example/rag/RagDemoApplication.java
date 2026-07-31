package com.example.rag;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 企业 RAG 知识库 Demo
 * 技术栈：Spring AI + DeepSeek（对话）+ Ollama（向量化）
 * 功能：PDF文档入库 + 语义检索问答
 */
@SpringBootApplication
public class RagDemoApplication {
    public static void main(String[] args) {
        SpringApplication.run(RagDemoApplication.class, args);
        System.out.println("========================================");
        System.out.println("RAG 知识库服务已启动");
        System.out.println("访问 http://localhost:8080 进行测试");
        System.out.println("========================================");
    }
}
