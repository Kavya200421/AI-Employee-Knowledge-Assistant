# AI Employee Knowledge Assistant

An enterprise-style employee assistant built with **Spring Boot + MySQL** that:

1. Manages employee records (CRUD)
2. Lets you upload HR policy PDFs, which get chunked, embedded, and stored
3. Answers employee questions using **RAG (Retrieval-Augmented Generation)** over those PDFs, with source citations
4. Uses a simple **AI agent** that decides whether to look up an employee record, check a leave balance, or search company policy

Built as an interview-prep / portfolio project for a **Software Engineer / Associate Software Engineer** role.

---

## 1. Problem Statement

New employees and existing staff constantly ask HR the same questions ("How many casual leaves do I get?", "What's the WFH policy?"). HR teams also spend time manually looking up employee records and leave balances. This project automates both:

- A chatbot that answers policy questions **grounded in actual company documents** (not hallucinated)
- An agent that can also answer personal questions like "What's my leave balance?" by calling real backend data

---

## 2. Features

- Employee CRUD REST API (Create, Read, Update, Delete)
- PDF upload → text extraction → chunking → embeddings → storage
- RAG chatbot with source citations (document name + page number)
- AI agent with 3 tools: `getEmployeeDetails`, `getLeaveBalance`, `searchCompanyPolicy`
- Simple, professional single-page frontend (HTML/CSS/vanilla JS) — no React
- Centralized error handling with proper HTTP status codes
- JUnit 5 + Mockito unit tests, and a MockMvc controller test
- No hardcoded secrets — LLM key comes from an environment variable

---

## 3. Tech Stack

| Layer        | Technology                              |
|--------------|------------------------------------------|
| Backend      | Java 17, Spring Boot 3.3, Maven          |
| Database     | MySQL (Spring Data JPA / Hibernate)      |
| PDF parsing  | Apache PDFBox                           |
| AI           | OpenAI-compatible Chat + Embeddings API  |
| Frontend     | HTML, CSS, vanilla JavaScript            |
| Testing      | JUnit 5, Mockito, AssertJ, MockMvc       |

---

## 4. Architecture

```
                        ┌────────────────────┐
                        │   Frontend (HTML/   │
                        │   CSS/JS) - static/  │
                        └─────────┬───────────┘
                                  │  fetch() calls
                                  ▼
                        ┌────────────────────┐
                        │  Spring Boot REST   │
                        │  Controllers        │
                        └─────────┬───────────┘
                                  ▼
                        ┌────────────────────┐
                        │   Service Layer     │
                        │  (business logic)   │
                        └───┬─────────────┬───┘
                            │             │
                            ▼             ▼
                 ┌──────────────┐   ┌───────────────────┐
                 │   MySQL       │   │   RAG Pipeline      │
                 │ (employees,   │   │  (Document          │
                 │  leave_bal.,  │   │  Processing →        │
                 │  chunks)      │   │  Embeddings →         │
                 └──────────────┘   │  Vector Search (MySQL)│
                                    │  → LLM → Answer +      │
                                    │  Source)                │
                                    └───────────────────┘
```

### AI Agent flow

```
User question
     │
     ▼
Router prompt to LLM: "which tool fits this question?"
     │
     ├── getEmployeeDetails(employeeId)  ──► MySQL employees table
     ├── getLeaveBalance(employeeId)     ──► MySQL leave_balances table
     └── searchCompanyPolicy(question)   ──► RAG pipeline (below)
     │
     ▼
Tool result fed back to LLM to phrase the final natural-language answer
     │
     ▼
Response returned to frontend (with sources, if any)
```

### RAG pipeline (used by `searchCompanyPolicy`)

```
Upload:  PDF → extract text per page (PDFBox) → split into ~800-char
         overlapping chunks → embed each chunk → store (text + embedding)
         in the document_chunks MySQL table

Query:   question → embed question → cosine similarity against all
         stored chunk embeddings (computed in Java) → take top 4 chunks
         above a similarity threshold → build a prompt: "answer ONLY
         from this context" → send to LLM → return answer + sources
```

**Note on the "vector database":** to keep this project simple enough for a fresher to fully own and explain, embeddings are stored as text in a MySQL table (`document_chunks`) and cosine similarity is computed in plain Java (`VectorStoreService`), instead of standing up a dedicated vector database like Pinecone or pgvector. This is a deliberate simplification — the README and interview guide call this out explicitly so you can speak to the tradeoff.

---

## 5. Database Design

**employees**
| column       | type         |
|--------------|--------------|
| id           | BIGINT PK    |
| name         | VARCHAR      |
| email        | VARCHAR (unique) |
| department   | VARCHAR      |
| designation  | VARCHAR      |

**leave_balances**
| column        | type      |
|---------------|-----------|
| id            | BIGINT PK |
| employee_id   | BIGINT (FK → employees.id, unique) |
| casual_leaves | INT       |
| sick_leaves   | INT       |
| earned_leaves | INT       |

**document_chunks** (our simplified vector store)
| column         | type          |
|----------------|---------------|
| id             | BIGINT PK     |
| document_name  | VARCHAR       |
| page_number    | INT           |
| chunk_text     | LONGTEXT      |
| embedding      | LONGTEXT (comma-separated floats) |

Schema is created automatically on first run via `spring.jpa.hibernate.ddl-auto=update`. A manual `database/schema.sql` is also provided if you prefer to create tables yourself, plus `database/sample_data.sql` with 5 sample employees and leave balances.

---

## 6. API Endpoints

### Employees
| Method | Path                    | Description          |
|--------|--------------------------|----------------------|
| POST   | `/api/employees`         | Create an employee   |
| GET    | `/api/employees`         | List all employees   |
| GET    | `/api/employees/{id}`    | Get one employee     |
| PUT    | `/api/employees/{id}`    | Update an employee   |
| DELETE | `/api/employees/{id}`    | Delete an employee   |

### Documents
| Method | Path                     | Description                       |
|--------|---------------------------|------------------------------------|
| POST   | `/api/documents/upload`   | Upload a PDF (multipart `file`)    |

### Chat / Agent
| Method | Path         | Description                                   |
|--------|--------------|------------------------------------------------|
| POST   | `/api/chat`  | Ask a question; body: `{ "question": "...", "employeeId": 1 }` |

---

## 7. Setup Instructions

### Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8+ running locally
- An LLM API key (OpenAI-compatible — e.g. an OpenAI API key)

### 7.1 MySQL Setup

Option A — let the app create everything automatically:
1. Just make sure MySQL is running on `localhost:3306` with a user (default `root`) that can create databases.
2. The app will auto-create the `ai_employee_assistant` database and tables on startup (`createDatabaseIfNotExist=true` + `ddl-auto=update`).

Option B — create it manually:
```bash
mysql -u root -p < database/schema.sql
mysql -u root -p < database/sample_data.sql
```

### 7.2 Configure the LLM API key (never hardcoded)

Set these as environment variables before running the app:

```bash
# macOS / Linux
export LLM_API_KEY=sk-your-key-here
export DB_USERNAME=root
export DB_PASSWORD=your-mysql-password

# Windows PowerShell
$env:LLM_API_KEY="sk-your-key-here"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your-mysql-password"
```

Optional overrides (defaults shown):
```bash
export LLM_BASE_URL=https://api.openai.com/v1
export LLM_CHAT_MODEL=gpt-4o-mini
export LLM_EMBEDDING_MODEL=text-embedding-3-small
```

These map to `application.properties`:
```properties
llm.api-key=${LLM_API_KEY:}
llm.base-url=${LLM_BASE_URL:https://api.openai.com/v1}
llm.chat-model=${LLM_CHAT_MODEL:gpt-4o-mini}
llm.embedding-model=${LLM_EMBEDDING_MODEL:text-embedding-3-small}
```

If `LLM_API_KEY` is not set, chat/document-upload endpoints return a clear `503 AI Service Unavailable` error instead of crashing.

### 7.3 How to Run

```bash
cd ai-employee-knowledge-assistant
mvn clean install
mvn spring-boot:run
```

Then open: **http://localhost:8080**

### 7.4 Load sample data (optional but recommended for demos)

After the app has started once (tables exist):
```bash
mysql -u root -p ai_employee_assistant < database/sample_data.sql
```

This gives you 5 employees (ids 1–5) with leave balances, so you can test `getEmployeeDetails` / `getLeaveBalance` right away.

### 7.5 Upload sample policy documents

Four ready-made sample PDFs are in `sample-documents/`:
- `Employee_Leave_Policy.pdf`
- `Work_From_Home_Policy.pdf`
- `Employee_Benefits_Policy.pdf`
- `Attendance_Policy.pdf`

Upload them from the **Document Upload** tab in the UI, or via curl:
```bash
curl -X POST http://localhost:8080/api/documents/upload \
  -F "file=@sample-documents/Employee_Leave_Policy.pdf"
```

---

## 8. Example Questions to Ask the Chatbot

1. How many casual leave days does an employee get per year?
2. What is the sick leave policy?
3. How many earned leave days are accrued per month?
4. Can unused casual leave carry forward to next year?
5. How many days can I work from home per week?
6. What are the core working hours for WFH?
7. When does the health insurance coverage start?
8. How much is the employee referral bonus?
9. What is the annual wellness allowance?
10. What are the standard working hours?
11. What happens if I'm late more than 3 times in a month?
12. How much can I claim for certifications or courses per year?
13. What's the process to apply for leave?
14. Is a medical certificate required for sick leave? (yes — for more than 2 consecutive days)
15. What is my leave balance? *(needs an Employee ID — routes to `getLeaveBalance` tool)*
16. What is my department and designation? *(needs an Employee ID — routes to `getEmployeeDetails` tool)*
17. What is the notice period for resignation? *(not in the sample docs — tests the "not found" path)*
18. Does the company provide a laptop for remote work?
19. How is the EPF contribution calculated?
20. What happens if performance drops while working from home?

---

## 9. Testing

```bash
mvn test
```

Included tests:
- `EmployeeServiceTest` — create, duplicate email rejection, get by id, not-found, list, delete
- `VectorStoreServiceTest` — cosine similarity ranking and top-K + threshold filtering
- `RagServiceTest` — blank question validation, "no documents uploaded" path
- `EmployeeControllerTest` — MockMvc slice tests for 201/400/404 behavior

---

## 10. Future Improvements

- Swap the MySQL-based similarity search for a real vector database (pgvector / Pinecone) for scale
- Add pagination and search/filter to the employee list
- Add authentication (Spring Security + JWT) so employees only see their own data
- Stream chat responses token-by-token instead of waiting for the full answer
- Add OpenAI function-calling (tool schemas) instead of the current prompt-based router, for more reliable tool selection
- Add integration tests with Testcontainers (real MySQL in Docker) instead of only unit tests
- Support multi-turn conversation memory in the chat (currently each question is independent)

---

## 11. Project Structure

```
ai-employee-knowledge-assistant/
├── pom.xml
├── README.md
├── INTERVIEW_GUIDE.md
├── .gitignore
├── database/
│   ├── schema.sql
│   └── sample_data.sql
├── sample-documents/
│   ├── Employee_Leave_Policy.pdf (+ .md source)
│   ├── Work_From_Home_Policy.pdf (+ .md source)
│   ├── Employee_Benefits_Policy.pdf (+ .md source)
│   └── Attendance_Policy.pdf (+ .md source)
└── src/
    ├── main/java/com/trinet/assistant/
    │   ├── AiEmployeeKnowledgeAssistantApplication.java
    │   ├── controller/   (EmployeeController, DocumentController, ChatController)
    │   ├── service/      (EmployeeService, DocumentService, EmbeddingService,
    │   │                   VectorStoreService, LlmService, RagService, AgentService)
    │   ├── repository/   (EmployeeRepository, LeaveBalanceRepository, DocumentChunkRepository)
    │   ├── entity/       (Employee, LeaveBalance, DocumentChunk)
    │   ├── dto/          (EmployeeDto, ChatRequest, ChatResponse, SourceDto)
    │   ├── exception/    (custom exceptions + GlobalExceptionHandler)
    │   └── config/       (AppConfig, LlmProperties)
    ├── main/resources/
    │   ├── application.properties
    │   └── static/ (index.html, style.css, script.js)
    └── test/java/com/trinet/assistant/
        ├── service/    (EmployeeServiceTest, VectorStoreServiceTest, RagServiceTest)
        └── controller/ (EmployeeControllerTest)
```

---

## Screenshots

Real screenshots of the live app.

### Chat

![AI assistant chat](ai-employee-knowledge-assistant/docs/screenshots/ai-assistant-chat.png)

### Chat answer

![AI assistant chat answer](ai-employee-knowledge-assistant/docs/screenshots/ai-assistant-chat-answer.png)

### Employees

![Employee list](ai-employee-knowledge-assistant/docs/screenshots/ai-assistant-employees.png)

### Documents

![Uploaded documents](ai-employee-knowledge-assistant/docs/screenshots/ai-assistant-documents.png)

### Demo video

[Watch the demo video (15.5s)](ai-employee-knowledge-assistant/docs/demo-video.mp4) — assembled from 31 real screenshots of the live app; it is not a continuous screen recording.
