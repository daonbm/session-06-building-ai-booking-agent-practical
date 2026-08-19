# Session 04: Xây dựng AI Agent & Kỹ thuật Function Calling

> **Môn học**: AI Integration in Action  
> **Học kỳ**: 04 | **Bài giảng**: Session 04  
> **Công nghệ**: Spring Boot 3.4.x + Spring AI 1.0.0 + OpenAI-compatible API

---

## 📐 Cấu trúc Dự án

```
session-04-building-ai-agent-and-function-calling-techniques/
├── build.gradle                          ← Dependencies & build config
├── settings.gradle                       ← Tên project
├── gradlew / gradlew.bat                 ← Gradle Wrapper (không cần cài Gradle)
├── gradle/wrapper/
│   └── gradle-wrapper.properties         ← Gradle 8.11.1
└── src/main/
    ├── java/com/example/agent/
    │   ├── Session04Application.java     ← Main class (entry point)
    │   ├── configuration/
    │   │   └── AgentConfiguration.java  ← [Lesson 01+03] ChatMemory + ChatClient
    │   ├── tools/
    │   │   └── BookingTools.java        ← [Lesson 02+03] @Tool Function Calling
    │   └── controller/
    │       └── BookingAgentController.java ← [Lesson 04] REST API Agent
    └── resources/
        ├── application.yml              ← Config chính (profile=local)
        ├── application-local.yml        ← Profile: 9Router localhost:20128
        └── application-cloud.yml        ← Profile: OpenRouter cloud
```

---

## 🗺️ Lessons & Files Tương ứng

| Lesson | Chủ đề | File chính |
|--------|--------|-----------|
| **01** | Chat Memory — Quản lý trạng thái hội thoại | `AgentConfiguration.java` |
| **02** | Function Calling — Khái niệm & cơ chế | `BookingTools.java` |
| **03** | Đóng gói Spring Service thành Tool | `BookingTools.java` + `AgentConfiguration.java` |
| **04** | AI Booking Agent (End-to-End) | `BookingAgentController.java` |

---

## 🚀 Chạy Ứng dụng

### Yêu cầu
- Java 21+
- 9Router đang chạy tại `http://localhost:20128` (hoặc cấu hình cloud)

### Bước 1: Cấu hình API Key

```powershell
# Windows PowerShell
$env:AI_API_KEY = "your-api-key-here"
```

```bash
# Linux/macOS
export AI_API_KEY="your-api-key-here"
```

### Bước 2: Chạy với Profile Local (9Router)

```powershell
# Windows
.\gradlew.bat bootRun --args="--spring.profiles.active=local"
```

```bash
# Linux/macOS
./gradlew bootRun --args="--spring.profiles.active=local"
```

### Bước 3: Chạy với Profile Cloud (OpenRouter)

```bash
export AI_API_KEY="sk-or-xxxx"   # OpenRouter API key
./gradlew bootRun --args="--spring.profiles.active=cloud"
```

---

## 🧪 Test API

Server chạy tại: `http://localhost:8080`

### Demo Lesson 01 — Chat Memory

```bash
# Turn 1: Hỏi về phòng Deluxe
curl "http://localhost:8080/api/v1/booking/chat?chatId=user-001&message=Còn phòng Deluxe ngày mai không?"

# Turn 2: Agent nhớ "phòng Deluxe" từ Turn 1
curl "http://localhost:8080/api/v1/booking/chat?chatId=user-001&message=Vậy tính tiền 2 phòng đó cho 3 đêm đi"

# Kiểm tra memory riêng biệt (chatId khác)
curl "http://localhost:8080/api/v1/booking/chat?chatId=user-002&message=Tôi muốn đặt phòng"
```

### Demo Lesson 02 & 03 — Function Calling

```bash
# LLM tự động gọi getRoomAvailability tool
curl "http://localhost:8080/api/v1/booking/chat?chatId=test&message=Ngày 2025-08-15 còn phòng Suite không?"

# LLM tự động gọi calculateTotalPrice tool
curl "http://localhost:8080/api/v1/booking/chat?chatId=test&message=Tính tiền 1 phòng Suite 5 đêm"

# LLM tự động gọi CẢ HAI tool liên tiếp
curl "http://localhost:8080/api/v1/booking/chat?chatId=test&message=Còn phòng Standard không? Và tổng tiền 2 phòng 2 đêm là bao nhiêu?"
```

---

## 🧠 Luồng Function Calling (Sơ đồ)

```
User Request
    │
    ▼
BookingAgentController
    │  chatId + message
    ▼
ChatClient.prompt()
    │
    ├── [Advisor] Load Chat History (by chatId)
    │       ↓
    │   InMemoryChatMemory → messages[]
    │
    ├── System Prompt (vai trò trợ lý + ngày hôm nay)
    │
    └── User Message
            │
            ▼
       OpenAI-compatible API (9Router/OpenRouter)
            │
            │ LLM nhận: [system, history, user, tools schema]
            │
            ▼
       LLM Decision:
        ┌─────────────────────┐
        │ Cần tool?           │
        │  YES → Tool Call    │
        │  NO  → Direct reply │
        └─────────────────────┘
                │
                │ Tool Call: { name, args }
                ▼
       Spring AI dispatches to Java
            │
            ├── BookingTools.getRoomAvailability(roomType, date)
            │       └── Returns: "Phòng Deluxe: còn 3 phòng..."
            │
            └── BookingTools.calculateTotalPrice(roomType, nights, qty)
                    └── Returns: "Tổng: 9,000,000 VNĐ..."
                            │
                            ▼
                   Tool Result → LLM
                            │
                            ▼
                   LLM synthesizes final answer
                            │
                            ▼
                   [Advisor] Save to ChatMemory
                            │
                            ▼
                   HTTP Response → User
```

---

## ⚙️ Cấu hình Quan trọng

### application.yml (mặc định)
```yaml
spring:
  ai:
    openai:
      base-url: ${AI_BASE_URL:http://localhost:20128}
      api-key: ${AI_API_KEY:test-key}
      chat.options:
        model: ${AI_MODEL:ag/gemini-2.5-flash}
```

### Bảng giá phòng (Mock Data)

| Loại phòng | Giá/đêm |
|-----------|---------|
| Standard  | 800.000 VNĐ |
| Deluxe    | 1.500.000 VNĐ |
| Suite     | 3.000.000 VNĐ |

---

## 📦 Dependencies Chính

```gradle
// Spring AI BOM — quản lý version tập trung
implementation 'org.springframework.ai:spring-ai-bom:1.0.0'

// OpenAI-compatible starter (hỗ trợ 9Router, OpenRouter, Gemini API)
implementation 'org.springframework.ai:spring-ai-openai-spring-boot-starter'

// Spring Web (REST Controller)
implementation 'org.springframework.boot:spring-boot-starter-web'
```

---

## 🔍 Kiểm tra Log khi Demo

Khi Function Calling được kích hoạt, bạn sẽ thấy:

```
[FUNCTION CALLING] LLM đã gọi getRoomAvailability(roomType='Deluxe', date='2025-08-01')
[FUNCTION CALLING] getRoomAvailability trả về: Phòng Deluxe ngày 2025-08-01: còn 3 phòng...
```

> 💡 **Tip giảng dạy**: Bật DEBUG log để thấy toàn bộ request/response JSON gửi tới LLM, bao gồm cả tool schema và tool call response.
