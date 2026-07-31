# 🏢 企业 RAG 知识库 Demo（DeepSeek）

> **Spring AI + DeepSeek 对话 + Ollama Embedding** | PDF 入库 | 语义检索问答

本分支将对话模型切换为 [DeepSeek API](https://api-docs.deepseek.com/zh-cn/)（OpenAI 兼容协议）。  
DeepSeek 当前不提供 Embedding 接口，因此文档向量化仍使用本地 Ollama。

## 架构

```
┌─────────────────┐
│   前端 (HTML)    │  ← localhost:8080
├─────────────────┤
│  Spring Boot    │  ← REST API
├─────────────────┤
│   Spring AI     │  ← RAG：解析 / 切片 / 检索 / 提示词
├────────┬────────┤
│ DeepSeek│ Ollama │
│ Chat    │ Embed  │
└────────┴────────┘
```

## 环境准备

### 1. DeepSeek API Key

在 [DeepSeek 开放平台](https://platform.deepseek.com/) 创建 Key，并确保账户有余额。

任选一种方式配置（**不要把 Key 提交到 Git**）：

```bash
# 方式 A：环境变量
export DEEPSEEK_API_KEY=sk-xxxxxxxx

# 方式 B：本地配置文件（已在 .gitignore 中忽略）
# src/main/resources/application-local.yml
# spring.ai.openai.api-key: sk-xxxxxxxx
```

### 2. Ollama（仅用于向量化）

```bash
brew install ollama   # 或按官网安装
ollama pull nomic-embed-text
ollama serve
```

## 快速启动

```bash
# 使用 local profile 读取 application-local.yml 中的 Key
mvn spring-boot:run -Dspring-boot.run.profiles=local

# 或仅使用环境变量
export DEEPSEEK_API_KEY=sk-xxxxxxxx
mvn spring-boot:run
```

浏览器打开：http://localhost:8080

## 模型配置

| 用途 | 配置项 | 默认值 |
|------|--------|--------|
| 对话 | `spring.ai.openai.chat.options.model` | `deepseek-v4-flash` |
| 向量 | `spring.ai.ollama.embedding.model` | `nomic-embed-text` |
| DeepSeek 地址 | `spring.ai.openai.base-url` | `https://api.deepseek.com` |

可改为 `deepseek-v4-pro` 以使用更强模型。

## 使用说明

1. 上传 PDF → 本地切片并向量化入库  
2. 提问 → 检索相关片段 → 调用 DeepSeek 生成回答  

注意：问答时会将检索到的文档片段发送给 DeepSeek 云端。

## API

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/knowledge/upload` | POST | 上传 PDF，`file` 字段 |
| `/api/knowledge/chat` | POST | `{"question":"..."}` |

## 许可证

MIT License
