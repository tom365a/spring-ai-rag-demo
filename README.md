# 🏢 企业私有化 RAG 知识库 Demo

> **Spring AI + Ollama 本地大模型** | 零外部依赖 | 数据不出域 | Java 企业级架构

## 项目定位

本项目是一个面向企业私有化部署的 **RAG（检索增强生成）知识库系统** Demo，演示如何基于 Java 技术栈，在完全离线的内网环境中搭建大模型问答能力。

**核心价值**：
- 📄 **PDF 自动解析**：上传企业文档，自动切片、向量化、入库
- 🔍 **语义检索**：基于 Embedding 的相似度搜索，精准定位相关片段
- 🤖 **本地大模型**：通过 Ollama 运行开源模型，无需调用 OpenAI/文心一言等外部 API
- 🏗️ **纯 Java 架构**：Spring Boot + Spring AI，符合企业现有技术栈
- 🔒 **数据安全**：所有数据本地存储，适合金融、医疗、法律、制造业等敏感场景

## 技术架构

```
┌─────────────────┐
│   前端 (HTML)    │  ← 浏览器访问 localhost:8080
├─────────────────┤
│  Spring Boot    │  ← REST API 层
│  - Controller   │
│  - Service      │
├─────────────────┤
│   Spring AI     │  ← RAG 核心逻辑
│  - PDF Reader   │  文档解析
│  - TextSplitter │  文本切片
│  - VectorStore  │  向量存储 (内存版)
│  - ChatClient   │  对话客户端
├─────────────────┤
│     Ollama      │  ← 本地大模型服务
│  - qwen2:7b     │  中文对话模型
│  - nomic-embed  │  文本向量化模型
└─────────────────┘
```

## 环境准备

### 1. 安装 Ollama（Mac/Linux/Windows 均支持）

```bash
# Mac
brew install ollama

# Linux
curl -fsSL https://ollama.com/install.sh | sh

# Windows
# 下载安装包：https://ollama.com/download/windows
```

### 2. 拉取本地模型

```bash
# 拉取中文对话模型（约4.4GB）
ollama pull qwen2:7b

# 拉取向量化模型（约275MB）
ollama pull nomic-embed-text

# 验证安装
ollama list
```

### 3. 启动 Ollama 服务

```bash
ollama serve
# 默认监听 http://localhost:11434
```

## 快速启动

```bash
# 1. 克隆项目
git clone https://github.com/YOUR_USERNAME/spring-ai-rag-demo.git
cd spring-ai-rag-demo

# 2. 编译运行（使用阿里云 Maven 镜像，国内下载飞快）
mvn clean install
mvn spring-boot:run

# 3. 浏览器打开
open http://localhost:8080
```

## 使用演示

### 第一步：上传企业文档

点击页面上传区域，选择 PDF 文件（如产品手册、技术文档、规章制度）。

系统会自动完成：
- PDF 按页读取
- 长文本智能切片（800 Token/块，重叠100 Token）
- 调用 `nomic-embed-text` 生成向量
- 存入 `SimpleVectorStore`（内存向量库）

### 第二步：知识库问答

在输入框提问，例如：
- "公司的售后服务政策是什么？"
- "数据安全如何保障？"
- "常见问题处理流程分几步？"

系统会：
1. 将问题向量化
2. 检索最相关的 3 个文本片段
3. 将片段作为上下文，调用 `qwen2:7b` 生成精准回答
4. 若资料不足，明确回复"根据现有资料无法回答"

## API 接口

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/knowledge/upload` | POST | 上传 PDF 文档，FormData 格式，字段名 `file` |
| `/api/knowledge/chat` | POST | 知识库问答，JSON 格式 `{"question":"..."}` |

### cURL 测试

```bash
# 上传文档
curl -X POST -F "file=@docs/sample-knowledge.pdf"   http://localhost:8080/api/knowledge/upload

# 问答
curl -X POST   -H "Content-Type: application/json"   -d '{"question":"公司的售后服务政策是什么？"}'   http://localhost:8080/api/knowledge/chat
```

## 为什么选择 Spring AI 而非 LangChain？

作为 Java 技术专家，我在评估企业 AI 落地方案时，发现：

| 维度 | Python/LangChain | Java/Spring AI |
|------|-----------------|----------------|
| 与现有系统集成 | 需要额外网关/服务 | 直接接入 Spring Cloud |
| 团队学习成本 | Java 团队需学 Python | 零成本，现有技能复用 |
| 企业安全合规 | 多语言环境难审计 | 统一 Java 技术栈 |
| 长期维护 | 人员流动风险高 | 符合企业招聘市场 |

**结论**：对于已有 Java 技术栈的企业，Spring AI 是 AI 私有化落地的最优解。

## 生产环境升级建议

当前 Demo 使用 `SimpleVectorStore`（内存存储），重启后数据丢失。生产环境建议替换为：

| 组件 | 推荐方案 | 说明 |
|------|---------|------|
| 向量数据库 | **PGVector** / Milvus / Redis Stack | 持久化存储，支持百万级向量 |
| 向量模型 | **BGE-M3** / GTE | 中文效果更优，支持长文本 |
| 大模型 | **Qwen2-72B** / Llama3-70B | 更大参数，推理能力更强 |
| 文档类型 | 增加 Word/Excel/Markdown 解析 | 覆盖更多企业文档格式 |
| 权限控制 | Spring Security + RBAC | 文档级/知识库级权限隔离 |

## 商业化场景（技术顾问变现方向）

作为 Java 技术专家 + 大模型训练师，您可以直接向企业销售以下服务：

1. **私有化知识库部署**：5-15万/项目
   - 内网部署大模型 + 企业文档问答系统
   - 适合有敏感数据的国企、医院、律所

2. **现有系统 AI 改造**：3-8万/模块
   - 在客户现有 Java 系统中接入 RAG 能力
   - 如：ERP 智能助手、OA 自动审批建议

3. **技术架构咨询**：1500-3000元/小时
   - 帮企业评估 AI 落地可行性
   - 输出私有化部署方案与选型建议

## 许可证

MIT License

---

> 本项目由 Java 技术专家基于 Spring AI 与大模型训练经验构建，
> 演示了传统企业如何零成本、低门槛地实现 AI 私有化落地。
