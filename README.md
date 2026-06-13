# PDF Processor — AI-Powered PDF Processing API

A Spring Boot backend service that provides PDF operations and AI-powered document analysis using Google Gemini.

一個 Spring Boot 後端服務，提供 PDF 操作功能，並整合 Google Gemini API 實現 AI 文件分析。

---

## Tech Stack

| Category | Technology |
|----------|------------|
| Language | Java 17 |
| Framework | Spring Boot 4.1 |
| PDF Processing | Apache PDFBox 3.0.2 |
| AI Integration | Google Gemini API (gemini-2.5-flash) |
| Database | H2 (in-memory) |
| Utilities | Lombok, Maven |

---

## Features / 功能

- **PDF Merge** — Combine multiple PDF files into one  
  合併多個 PDF 檔案成單一檔案

- **AI Summarization** — Extract text from PDF and generate a concise summary via Gemini  
  抽取 PDF 文字並透過 Gemini 生成摘要

- **AI Classification** — Classify documents into categories: `TECHNICAL` / `BUSINESS` / `LEGAL` / `GENERAL`  
  將文件分類為：技術 / 商業 / 法律 / 一般

- **Process History** — Query past summarization and classification records  
  查詢歷史處理紀錄

---

## How to Run / 執行方式

**Prerequisites:** JDK 17, Maven

```bash
# Set your Gemini API key / 設定 Gemini API Key
export GEMINI_API_KEY=your_api_key_here

# Start the application / 啟動服務
cd pdf-processor
mvn spring-boot:run
```

The service starts at `http://localhost:8080`.

---

## API Endpoints

### PDF Operations

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/pdf/merge` | Merge multiple PDFs → returns merged PDF bytes |
| `POST` | `/api/pdf/summarize` | Upload PDF → returns AI summary |
| `POST` | `/api/pdf/classify` | Upload PDF → returns document category |

### Query History

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/documents` | Get all processing records |
| `GET` | `/api/documents/{id}` | Get specific record by ID |

### Example Requests / 範例

```bash
# Summarize a PDF
curl -X POST http://localhost:8080/api/pdf/summarize \
  -F "file=@/path/to/document.pdf"

# Merge PDFs
curl -X POST http://localhost:8080/api/pdf/merge \
  -F "files=@file1.pdf" -F "files=@file2.pdf" \
  --output merged.pdf

# Get all records
curl http://localhost:8080/api/documents
```

---

## Design Decisions / 設計決策

### 1. Constructor Injection over Field Injection
All dependencies use constructor injection instead of `@Autowired` field injection.  
全部依賴使用 constructor injection，不使用 field injection。

> Enables `final` fields (immutability), makes dependencies explicit, and simplifies unit testing without a Spring context.  
> 可以使用 `final` 確保不可變性，依賴關係一目瞭然，單元測試不需要啟動 Spring context。

### 2. Interface + Multiple Implementations for AI Service
`AiService` interface with `MockAiService` and `GeminiAiService` implementations.  
`AiService` 介面搭配 `MockAiService` 和 `GeminiAiService` 兩種實作。

> Decouples the controller from any specific AI provider. `MockAiService` allows development and testing without a real API key; switching implementations requires no code changes.  
> 讓 Controller 與 AI 提供商解耦。`MockAiService` 讓開發測試不依賴真實 API，切換實作不需要改動任何程式碼。

### 3. DTO and Entity Separation
API responses use dedicated DTO classes (`SummaryResponse`, `ClassifyResponse`) instead of returning JPA entities directly.  
API 回應使用獨立的 DTO，不直接回傳 JPA Entity。

> Avoids exposing database schema through the API, reduces coupling between persistence layer and API contract.  
> 避免將資料庫結構直接暴露給 API，降低持久層與 API 之間的耦合。

### 4. Custom Exception + Global Exception Handler
`PdfProcessingException` (extends `RuntimeException`) handled centrally by `GlobalExceptionHandler` (`@RestControllerAdvice`).  
自定義 `PdfProcessingException` 搭配 `GlobalExceptionHandler` 統一處理。

> Centralizes error handling, produces consistent JSON error responses, and avoids scattering try-catch blocks across controllers.  
> 統一錯誤處理邏輯，確保一致的 JSON 錯誤回應格式，避免在 Controller 中散落 try-catch。

### 5. Retry with Exponential Backoff
Gemini API calls retry up to 3 times on HTTP 429 (rate limit), with wait times of 2s → 4s → 8s.  
Gemini API 呼叫在遇到 429（超額）時最多重試 3 次，等待時間為 2s → 4s → 8s。

> The free tier of Gemini API has strict rate limits. Exponential backoff prevents hammering the API during busy periods — a pattern applied from real-world experience handling telecom API instability.  
> Gemini 免費 tier 有嚴格的頻率限制。指數退避避免在 API 繁忙時持續打入，這個模式來自實際維運電信商 API 的經驗。

### 6. API Key via Environment Variable
`GEMINI_API_KEY` is read from the environment; never hardcoded.  
API Key 從環境變數讀取，不寫死在程式碼中。

> Follows the 12-factor app principle for configuration management. Prevents accidental credential leaks in version control.  
> 遵循 12-factor app 的設定管理原則，防止敏感資訊意外進入版控。

### 7. Gemini Client as a Spring Bean
`Client` is instantiated in `GeminiConfig` (`@Configuration`) and injected as a singleton bean.  
`Client` 在 `GeminiConfig` 中建立並以 singleton Bean 注入。

> Centralizes client construction, ensures only one `Client` instance exists, and makes the `Client` mockable in unit tests.  
> 集中管理 Client 建立邏輯，確保全域只有一個實例，且測試時可以直接注入 mock。
