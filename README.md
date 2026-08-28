# 🤖 Rikkei Internal AI Assistant

```
 ██████╗ ██╗██╗  ██╗██╗  ██╗███████╗██╗
 ██╔══██╗██║██║ ██╔╝██║ ██╔╝██╔════╝██║
 ██████╔╝██║█████╔╝ █████╔╝ █████╗  ██║
 ██╔══██╗██║██╔═██╗ ██╔═██╗ ██╔══╝  ██║
 ██║  ██║██║██║  ██╗██║  ██╗███████╗██║
 ╚═╝  ╚═╝╚═╝╚═╝  ╚═╝╚═╝  ╚═╝╚══════╝╚═╝
      Internal AI Assistant v1.0
```

A production-ready **RAG + AI Tool Calling** chatbot built for Rikkeisoft internal HR operations, powered by **Spring Boot 4.1**, **Spring AI 2.0**, **PGVector**, and **OpenRouter**.

---

## ✨ Features

| Feature | Technology |
|---|---|
| Chat RAG | Spring AI `QuestionAnswerAdvisor` + PGVector |
| Embeddings | `text-embedding-3-small` via OpenRouter |
| LLM | `openai/gpt-4.1-mini` via OpenRouter |
| Tool Calling | Spring AI `@Tool` (5 HR tools) |
| Document ingestion | PDF, DOCX, TXT via PagePdfDocumentReader + Tika |
| Database | PostgreSQL on Supabase |
| Migrations | Flyway |
| Framework | Spring Boot 4.1, Java 21, Gradle |

---

## 🏗️ Architecture

```
┌──────────────────────────────────────────────────────────────────────┐
│                         REST API Layer                               │
│  POST /api/chat   POST /api/documents/upload   GET /api/employees   │
└───────────────────────────┬──────────────────────────────────────────┘
                            │
┌───────────────────────────▼──────────────────────────────────────────┐
│                         ChatService                                  │
│                                                                      │
│   User Message                                                       │
│       ↓                                                              │
│   ChatClient (system prompt + advisors + tools)                      │
│       ↓                                                              │
│   QuestionAnswerAdvisor ──→ PgVectorStore (HNSW + COSINE)           │
│       ↓                                                              │
│   Tool Calling (HrTools) ──→ PostgreSQL (JPA)                       │
│       ↓                                                              │
│   Final Answer + Sources                                             │
└──────────────────────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────────────────┐
│                       Ingestion Pipeline                             │
│                                                                      │
│   MultipartFile → Resource → PagePdfDocumentReader / TikaReader     │
│       → TokenTextSplitter (chunk=600, minChars=120)                  │
│       → text-embedding-3-small (1536 dims)                          │
│       → PgVectorStore (HNSW index)                                  │
└──────────────────────────────────────────────────────────────────────┘
```

---

## 📁 Project Structure

```
th/
├── build.gradle                          # Gradle build with Spring AI 2.0 BOM
├── settings.gradle
├── .env.example                          # Environment variable template
├── src/
│   └── main/
│       ├── java/com/rikkei/th/
│       │   ├── AssistantApplication.java # Main entry point
│       │   ├── config/
│       │   │   └── AiConfig.java         # ChatClient + QuestionAnswerAdvisor + Tools
│       │   ├── controller/
│       │   │   ├── ChatController.java
│       │   │   ├── DocumentController.java
│       │   │   ├── EmployeeController.java
│       │   │   ├── DepartmentController.java
│       │   │   └── LeaveRequestController.java
│       │   ├── dto/
│       │   │   ├── ChatRequest.java
│       │   │   ├── ChatResponse.java
│       │   │   ├── SourceResponse.java
│       │   │   ├── EmployeeResponse.java
│       │   │   ├── DepartmentResponse.java
│       │   │   ├── LeaveRequestResponse.java
│       │   │   └── DocumentResponse.java
│       │   ├── entity/
│       │   │   ├── Department.java
│       │   │   ├── Employee.java
│       │   │   ├── LeaveRequest.java
│       │   │   └── InternalDocument.java
│       │   ├── exception/
│       │   │   ├── GlobalExceptionHandler.java
│       │   │   ├── ResourceNotFoundException.java
│       │   │   └── ValidationException.java
│       │   ├── repository/
│       │   │   ├── DepartmentRepository.java
│       │   │   ├── EmployeeRepository.java
│       │   │   ├── LeaveRequestRepository.java
│       │   │   └── InternalDocumentRepository.java
│       │   ├── service/
│       │   │   ├── ChatService.java
│       │   │   ├── DocumentService.java
│       │   │   ├── IngestService.java
│       │   │   ├── EmployeeService.java
│       │   │   ├── DepartmentService.java
│       │   │   └── LeaveRequestService.java
│       │   └── tools/
│       │       └── HrTools.java          # 5 @Tool methods
│       └── resources/
│           ├── application.yml
│           └── db/migration/
│               └── V1__init_schema_and_data.sql
└── src/test/
```

---

## ⚙️ Prerequisites

- Java 21+
- Gradle 8+
- A [Supabase](https://supabase.com) project with PostgreSQL
- An [OpenRouter](https://openrouter.ai) API key

---

## 🗃️ Supabase Setup

### 1. Create a Supabase project

Go to [https://supabase.com](https://supabase.com) and create a new project.

### 2. Enable the pgvector extension

In the Supabase SQL Editor, run:

```sql
CREATE EXTENSION IF NOT EXISTS vector;
```

### 3. Get your connection string

In **Project Settings → Database → Connection string**, copy the **URI** (with pooler if available):

```
jdbc:postgresql://aws-0-ap-northeast-2.pooler.supabase.com:5432/postgres?user=postgres.<project-ref>&password=<password>&sslmode=require
```

> **Note**: Spring AI's PGVector auto-creates the `vector_store` table when `initialize-schema: true`.

---

## 🔐 Environment Variables

Copy `.env.example` to `.env` and fill in:

| Variable | Description |
|---|---|
| `OPENROUTER_API_KEY` | Your OpenRouter API key (starts with `sk-or-v1-...`) |
| `DATASOURCE_URL` | JDBC URL for your Supabase PostgreSQL instance |
| `DATASOURCE_USERNAME` | Database username (e.g., `postgres.your-project-ref`) |
| `DATASOURCE_PASSWORD` | Database password |

### Option A — IntelliJ / VSCode `.env` plugin

Set the four variables in your IDE run configuration or via a `.env` file.

### Option B — `application.yml` override (quick start)

Replace the `${...}` placeholders in `src/main/resources/application.yml` directly:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://aws-0-ap-northeast-2.pooler.supabase.com:5432/postgres?user=postgres.xxxxx&password=MY_PASS&sslmode=require
  ai:
    openai:
      api-key: sk-or-v1-xxxxxxxxxxxxxxxx
```

---

## 🚀 Running the Application

```bash
# Option 1: Using Gradle wrapper
./gradlew bootRun

# Option 2: With environment variables inline
OPENROUTER_API_KEY=sk-or-v1-xxx DATASOURCE_URL=... ./gradlew bootRun

# Option 3: Build JAR and run
./gradlew build
java -jar build/libs/rikkei-internal-ai-assistant-1.0.0.jar
```

On Windows PowerShell:
```powershell
$env:OPENROUTER_API_KEY="sk-or-v1-xxx"
$env:DATASOURCE_URL="jdbc:postgresql://..."
$env:DATASOURCE_USERNAME="postgres.xxxxx"
$env:DATASOURCE_PASSWORD="your-password"
.\gradlew.bat bootRun
```

The application starts at **http://localhost:8080**.

---

## 📋 API Reference

### Chat

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/chat` | Send a message to the AI assistant |

### Documents

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/documents/upload` | Upload & ingest a document (multipart) |
| POST | `/api/documents/ingest` | Alias for upload |
| GET | `/api/documents` | List all active documents |
| GET | `/api/documents/search?q=<keyword>` | Search documents by keyword |
| DELETE | `/api/documents/{id}` | Soft-delete a document |

### Employees

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/employees` | List all employees (optional `?keyword=`) |
| GET | `/api/employees/{id}` | Get employee by ID |

### Departments

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/departments` | List all departments with employee count |
| GET | `/api/departments/{id}` | Get department by ID |

### Leave Requests

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/leave-requests` | List all (optional `?employee=` or `?status=`) |

---

## 🧪 10 curl Test Cases

### Test 1 — Chat: Employee department lookup (triggers Tool Calling)
```bash
curl -s -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message":"Nguyễn Văn An thuộc phòng nào?"}' | python -m json.tool
```

### Test 2 — Chat: Policy + leave days (RAG + Tool Calling combined)
```bash
curl -s -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message":"Theo chính sách công ty Nguyễn Văn An được nghỉ bao nhiêu ngày mỗi năm và năm nay anh ấy đã nghỉ bao nhiêu ngày?"}' | python -m json.tool
```

### Test 3 — Chat: Count employees in a department (Tool Calling)
```bash
curl -s -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message":"Phòng IT hiện có bao nhiêu nhân viên?"}' | python -m json.tool
```

### Test 4 — Chat: List employees in a department (Tool Calling)
```bash
curl -s -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message":"Danh sách nhân viên phòng HR là những ai?"}' | python -m json.tool
```

### Test 5 — Chat: Leave requests for Trần Thị Bình (Tool Calling)
```bash
curl -s -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message":"Trần Thị Bình đã nộp những đơn nghỉ phép nào trong năm nay?"}' | python -m json.tool
```

### Test 6 — Upload a document for RAG
```bash
curl -s -X POST http://localhost:8080/api/documents/upload \
  -F "file=@/path/to/Rikkeisoft_SoTayNhanVien_2026.pdf" \
  -F "description=Sổ tay nhân viên Rikkeisoft 2026" | python -m json.tool
```

### Test 7 — List all ingested documents
```bash
curl -s http://localhost:8080/api/documents | python -m json.tool
```

### Test 8 — List all employees
```bash
curl -s http://localhost:8080/api/employees | python -m json.tool
```

### Test 9 — List all departments with employee counts
```bash
curl -s http://localhost:8080/api/departments | python -m json.tool
```

### Test 10 — List leave requests for Nguyễn Văn An via REST API
```bash
curl -s "http://localhost:8080/api/leave-requests?employee=Nguyễn Văn An" | python -m json.tool
```

---

## 🤖 AI Tools Available

The assistant automatically invokes these tools when relevant:

| Tool | Method | Description |
|---|---|---|
| 1 | `searchEmployee(fullName)` | Search employee by name |
| 2 | `searchDepartment(name)` | Search department by name |
| 3 | `countEmployeesByDepartment(departmentName)` | Count employees in department |
| 4 | `findLeaveRequests(employeeName)` | Find all leave requests + yearly summary |
| 5 | `findEmployeesByDepartment(departmentName)` | List all employees in department |

---

## 📦 Technology Stack

```
Java 21
Spring Boot 4.1.0
Spring AI 2.0.0
  ├── spring-ai-starter-model-openai        (LLM + Embeddings via OpenRouter)
  ├── spring-ai-starter-vector-store-pgvector (PGVector RAG)
  ├── spring-ai-starter-advisors-vector-store (QuestionAnswerAdvisor)
  ├── spring-ai-pdf-document-reader          (PDF ingestion)
  └── spring-ai-tika-document-reader         (DOCX, TXT ingestion)
PostgreSQL 15+ (Supabase)
pgvector extension (HNSW index, COSINE_DISTANCE, 1536 dims)
Flyway (auto database migration)
Lombok
Gradle
```

---

## 🛠️ Troubleshooting

### `vector extension not found`
Run `CREATE EXTENSION IF NOT EXISTS vector;` in your Supabase SQL Editor.

### `SSL connection error`
Make sure your DATASOURCE_URL includes `?sslmode=require`.

### `401 Unauthorized from OpenRouter`
Verify your `OPENROUTER_API_KEY` is set correctly and has credit.

### `No documents found for RAG`
Upload at least one document via `POST /api/documents/upload` before asking policy questions.

---

## 📝 License

Internal use only — Rikkeisoft © 2026
