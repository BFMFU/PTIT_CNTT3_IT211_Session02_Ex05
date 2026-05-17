# Genie Web Service - Part 1 Analysis: Logic Design

## Executive Summary

This document provides a detailed analysis of how the Genie Web Service is designed to handle 3 wishes with proper HTTP semantics, state management, and business logic error handling.

---

## 1. API Endpoint Design - 3 Wishes

### 1.1 Three Main Wish Endpoints

#### **Wish 1: Tech Career Help**
```
Endpoint: POST /api/wishes/tech-help
HTTP Method: POST (Create Resource)
Purpose: Request technology career advice and guidance
```

**Request Example:**
```json
{
  "content": "Tôi muốn trở thành Java Developer"
}
```

**Why POST?**
- Creates a new wish record in the database
- Represents a state change (consuming one wish)
- Follows REST convention: POST for resource creation

---

#### **Wish 2: Finance Guidance**
```
Endpoint: POST /api/wishes/finance
HTTP Method: POST (Create Resource)
Purpose: Request financial advice and money management tips
```

**Request Example:**
```json
{
  "content": "Làm cách nào để tiết kiệm tiền?"
}
```

**Why POST?**
- Same reasoning as Wish 1
- Creates a persistent record of the financial wish

---

#### **Wish 3: Health Advice**
```
Endpoint: POST /api/wishes/health
HTTP Method: POST (Create Resource)
Purpose: Request health and wellness guidance
```

**Request Example:**
```json
{
  "content": "Tôi muốn khỏe mạnh hơn"
}
```

**Why POST?**
- Consistent with other wish endpoints
- Creates a health wish record

---

### 1.2 Supporting Endpoints (Helper APIs)

#### **Get Wish History**
```
Endpoint: GET /api/wishes/history
HTTP Method: GET (Retrieve Read-Only Data)
Purpose: View all wishes made (successful and rejected)
```

**Why GET?**
- Retrieves data without modifying server state
- Safe and idempotent operation
- Returns complete audit trail

---

#### **Check Remaining Wishes**
```
Endpoint: GET /api/wishes/remaining
HTTP Method: GET (Retrieve Count)
Purpose: Check how many wishes are left
```

**Why GET?**
- Safe query endpoint
- No side effects, just retrieval

---

#### **Reset Wishes (Testing Only)**
```
Endpoint: POST /api/wishes/reset
HTTP Method: POST (State Modification)
Purpose: Reset the wish counter for testing
```

**Why POST?**
- Modifies server state
- Not a standard resource creation, but state change

---

## 2. HTTP Status Codes: Design Rationale

### 2.1 Success Scenarios

| Status Code | Scenario | Response |
|---|---|---|
| **201 Created** | Wish successfully processed | Returns complete wish object with `status: "SUCCESS"` and `wishResult` with genie's response |

**Example 201 Response:**
```json
{
  "id": 1,
  "wishType": "TECH_HELP",
  "wishContent": "Tôi muốn trở thành Java Developer",
  "wishResult": "🧙 Thần đèn nói: Java là ngôn ngữ mạnh mẽ!...",
  "status": "SUCCESS",
  "rejectionReason": null,
  "createdAt": "2024-05-17 10:30:45",
  "wishesRemaining": 2
}
```

**Why 201?**
- HTTP standard: 201 Created = resource successfully created
- Indicates a new database record was created
- More precise than 200 OK

---

### 2.2 Business Logic Error: Out of Wishes

| Status Code | Scenario | Response |
|---|---|---|
| **403 Forbidden** | Attempted to make 4th wish (limit exceeded) | Error message in JSON format |

**Trigger Condition:**
- User has already made 3 wishes
- Attempts another POST to any wish endpoint
- `wishesUsed >= MAX_WISHES`

**Example 403 Response:**
```json
{
  "status": 403,
  "message": "Thần đèn đã hết lượt ước! Bạn đã dùng hết 3 điều ước của mình.",
  "error": "FORBIDDEN",
  "timestamp": "2024-05-17 10:35:20",
  "path": "/api/wishes/tech-help"
}
```

**Why 403 Forbidden?**
- HTTP standard: 403 = server understands request but refuses to fulfill it
- Perfect fit: Genie understands the wish but CAN'T grant it (business rule)
- Distinct from 404 (resource not found) or 400 (malformed request)
- Clearly communicates: "You're not allowed to do this"

**Key Point:** The wish IS saved to database with status `REJECTED` for audit purposes

---

### 2.3 Business Logic Error: Invalid Wish Content

| Status Code | Scenario | Response |
|---|---|---|
| **400 Bad Request** | Wish violates business rules (e.g., requesting magical wealth) | Error message explaining why wish was rejected |

**Trigger Conditions:**
1. Empty content: `"content": ""`
2. Null/missing content field
3. Forbidden wish: e.g., "Tôi muốn trở nên giàu có bằng phép thuật kỳ diệu"

**Example 400 Response (Empty Content):**
```json
{
  "status": 400,
  "message": "Yêu cầu không hợp lệ: Nội dung điều ước không thể trống",
  "error": "BAD_REQUEST",
  "timestamp": "2024-05-17 10:36:15",
  "path": "/api/wishes/tech-help"
}
```

**Example 400 Response (Forbidden Wish - Magical Wealth):**
```json
{
  "status": 400,
  "message": "Thần đèn không thể giúp bạn trở nên giàu có một cách kỳ diệu. Thay vào đó, tôi có thể giúp bạn lập kế hoạch tiết kiệm và đầu tư thông minh!",
  "error": "BAD_REQUEST",
  "timestamp": "2024-05-17 10:36:45",
  "path": "/api/wishes/finance"
}
```

**Why 400 Bad Request?**
- HTTP standard: 400 = client error, malformed request data
- Covers: missing fields, empty values, invalid content
- Genie provides helpful feedback about what went wrong
- Shows the system is intelligent: explains why it can't fulfill impossibilities

**Key Point:** The wish IS saved with status `REJECTED` and `rejectionReason` recorded

---

### 2.4 Summary: Status Code Decision Table

| HTTP Code | When Used | Business Meaning | Wish Saved? |
|-----------|-----------|-----------------|-----------|
| **201 Created** | Wish accepted & processed | ✅ Wish granted successfully | ✅ YES (SUCCESS) |
| **400 Bad Request** | Invalid/forbidden content or missing fields | ❌ Genie cannot/won't grant this | ✅ YES (REJECTED) |
| **403 Forbidden** | Out of wishes (≥3 wishes used) | ❌ No more wishes available | ✅ YES (REJECTED) |
| **500 Internal Error** | Unexpected server error | 💥 Server problem | ❌ NO |

---

## 3. Wish Counter & State Management

### 3.1 Static Variable Approach

```java
private static int wishesUsed = 0;
private static final int MAX_WISHES = 3;
```

**How It Works:**

1. **Initial State:** `wishesUsed = 0` (3 wishes available)
2. **After 1st Wish:** `wishesUsed = 1` (2 wishes remaining)
3. **After 2nd Wish:** `wishesUsed = 2` (1 wish remaining)
4. **After 3rd Wish:** `wishesUsed = 3` (0 wishes remaining)
5. **4th Request:** Check fails → 403 Forbidden returned

**Validation Logic:**
```
if (wishesUsed >= MAX_WISHES) {
    throw new NoWishesLeftException("Thần đèn đã hết lượt ước!");
}
```

**Across All Endpoints:**
- Tech-help wish uses 1 counter increment
- Finance wish uses 1 counter increment
- Health wish uses 1 counter increment
- **Total pool: 3 wishes across ANY combination of endpoints**

**Example Combinations:**
- ❌ 4x Tech-help = FORBIDDEN on 4th
- ✅ 1x Tech-help + 1x Finance + 1x Health = 3 wishes used
- ✅ 3x Finance = 3 wishes used (all remaining wishes for finance)

---

### 3.2 Why Static Variable?

| Approach | Pros | Cons | Used? |
|----------|------|------|-------|
| **Static Variable** | Simple, fast, no DB overhead, perfect for learning | Resets on server restart | ✅ YES |
| **Database** | Persistent, survives restarts | Slower, overkill for this project | ❌ Only for history |
| **Session** | Per-user limits possible | Complex, multiple servers issue | ❌ NO |
| **Request Counter** | Impossible to track across requests | Not viable | ❌ NO |

---

## 4. Wish History: Storage & Retrieval

### 4.1 Database Schema - Wish Entity

```java
@Entity
@Table(name = "wishes")
public class Wish {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;                    // Auto-incrementing primary key
    
    private String wishType;            // TECH_HELP, FINANCE, HEALTH
    private String wishContent;         // User's wish text
    private String wishResult;          // Genie's response (or null if rejected)
    private String status;              // SUCCESS or REJECTED
    private String rejectionReason;     // Why it was rejected (if applicable)
    private LocalDateTime createdAt;    // Timestamp of wish creation
}
```

### 4.2 Data Examples in Database

**Successful Wish:**
```
id: 1
wishType: TECH_HELP
wishContent: Tôi muốn trở thành Java Developer
wishResult: 🧙 Thần đèn nói: Java là ngôn ngữ mạnh mẽ!...
status: SUCCESS
rejectionReason: null
createdAt: 2024-05-17 10:30:45
```

**Rejected Wish (Out of Wishes):**
```
id: 4
wishType: TECH_HELP
wishContent: Tôi muốn một mong muốn thứ tư
wishResult: null
status: REJECTED
rejectionReason: Thần đèn đã hết lượt ước! Bạn đã dùng hết 3 điều ước của mình.
createdAt: 2024-05-17 10:35:20
```

**Rejected Wish (Invalid Content):**
```
id: 3
wishType: FINANCE
wishContent: Tôi muốn trở nên giàu có bằng phép thuật kỳ diệu
wishResult: null
status: REJECTED
rejectionReason: Thần đèn không thể giúp bạn trở nên giàu có một cách kỳ diệu...
createdAt: 2024-05-17 10:32:10
```

### 4.3 Retrieval: History Endpoint API

**Endpoint:**
```
GET /api/wishes/history
```

**Query:**
```java
// WishRepository
List<Wish> findAllByOrderByCreatedAtDesc();

// WishService
public List<WishResponse> getWishHistory() {
    return wishRepository.findAllByOrderByCreatedAtDesc()
            .stream()
            .map(this::buildWishResponse)
            .collect(Collectors.toList());
}
```

**Response (200 OK):**
```json
[
  {
    "id": 3,
    "wishType": "HEALTH",
    "wishContent": "Tôi muốn khỏe mạnh hơn",
    "wishResult": "🧙 Thần đèn nói: Tập luyện 30 phút mỗi ngày...",
    "status": "SUCCESS",
    "rejectionReason": null,
    "createdAt": "2024-05-17 10:32:10",
    "wishesRemaining": 0
  },
  {
    "id": 2,
    "wishType": "FINANCE",
    "wishContent": "Làm cách nào để tiết kiệm tiền",
    "wishResult": "🧙 Thần đèn nói: Tiết kiệm 20-30% thu nhập...",
    "status": "SUCCESS",
    "rejectionReason": null,
    "createdAt": "2024-05-17 10:31:30",
    "wishesRemaining": 1
  },
  {
    "id": 1,
    "wishType": "TECH_HELP",
    "wishContent": "Tôi muốn trở thành Java Developer",
    "wishResult": "🧙 Thần đèn nói: Java là ngôn ngLanguage mạnh mẽ!...",
    "status": "SUCCESS",
    "rejectionReason": null,
    "createdAt": "2024-05-17 10:30:45",
    "wishesRemaining": 2
  }
]
```

**Sorting:** Newest wishes first (DESC by createdAt)

**What's Included:** ALL wishes - both successful AND rejected (complete audit trail)

---

## 5. Genie's Intelligent Response Logic

### 5.1 Content-Based Response Generation

The genie analyzes wish content to provide context-aware responses:

**Tech Help Analysis:**
```
IF content contains "java" → Java career advice
IF content contains "python" → Python/AI guidance
IF content contains "frontend" → Frontend development path
ELSE → General tech career advice
```

**Finance Analysis:**
```
IF content contains "tiết kiệm" OR "save" → Savings tips
IF content contains "đầu tư" OR "invest" → Investment guidance
IF content contains "nợ" OR "debt" → Debt repayment strategy
ELSE → General financial advice
```

**Health Analysis:**
```
IF content contains "tập luyện" OR "exercise" → Exercise tips
IF content contains "ăn" OR "diet" → Nutrition guidance
IF content contains "ngủ" OR "sleep" → Sleep improvement
ELSE → General wellness advice
```

### 5.2 Forbidden Wish Detection

```java
private boolean isWishForbidden(String content) {
    String lower = content.toLowerCase();
    return (lower.contains("giàu") || lower.contains("giàu có")) && 
           (lower.contains("kỳ tích") || lower.contains("phép thuật"));
}
```

**Example Forbidden Wishes:**
- ❌ "Tôi muốn trở nên giàu có bằng phép thuật kỳ diệu"
- ❌ "Làm cho tôi giàu bằng kỳ tích"

**Genie's Intelligent Response:**
```
"Thần đèn không thể giúp bạn trở nên giàu có một cách kỳ diệu. 
Thay vào đó, tôi có thể giúp bạn lập kế hoạch tiết kiệm và 
đầu tư thông minh!"
```

This is both firm (rejects impossible wish) and helpful (offers alternative)!

---

## 6. Exception Handling: GlobalExceptionHandler

### 6.1 Centralized Error Handling Architecture

```java
@ControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(NoWishesLeftException.class)
    → 403 Forbidden
    
    @ExceptionHandler(InvalidWishException.class)
    → 400 Bad Request
    
    @ExceptionHandler(Exception.class)
    → 500 Internal Server Error
}
```

### 6.2 Exception Flow Examples

**Scenario 1: Out of Wishes**
```
Request: POST /api/wishes/tech-help (4th wish)
    ↓
WishService checks: wishesUsed (3) >= MAX_WISHES (3) ✓
    ↓
Throws: new NoWishesLeftException(...)
    ↓
GlobalExceptionHandler.handleNoWishesLeftException()
    ↓
Response: 403 Forbidden + JSON error
```

**Scenario 2: Empty Content**
```
Request: POST /api/wishes/tech-help { "content": "" }
    ↓
WishService validates: content.isEmpty() ✓
    ↓
Throws: new InvalidWishException(...)
    ↓
GlobalExceptionHandler.handleInvalidWishException()
    ↓
Response: 400 Bad Request + JSON error
```

**Scenario 3: Forbidden Wish**
```
Request: POST /api/wishes/finance { "content": "trở nên giàu có bằng phép thuật kỳ diệu" }
    ↓
WishService checks: isWishForbidden() ✓
    ↓
Throws: new InvalidWishException(...)
    ↓
GlobalExceptionHandler.handleInvalidWishException()
    ↓
Response: 400 Bad Request + JSON error
```

---

## 7. Design Decision Summary

### Key Design Principles

| Principle | Implementation | Benefit |
|-----------|---|---|
| **RESTful** | POST for creating wishes, GET for retrieving | Follows industry standards |
| **Intelligent** | Content-based response generation | Genie seems truly wise |
| **Comprehensive** | All wishes (success/failure) logged | Complete audit trail |
| **Clear Communication** | Different HTTP codes for different scenarios | Client knows exactly what happened |
| **Business Logic First** | Centralized exception handling | Consistent error responses |
| **Simple State** | Static variable for wish counter | Fast, easy to understand |
| **Graceful Degradation** | Still saves rejected wishes | History is never lost |

---

## 8. Comparison with Alternatives

### Alternative 1: Use 400 for All Errors
```
User exhausts wishes → 400 Bad Request
Invalid content → 400 Bad Request
Problem: Client can't distinguish between input error vs. business rule violation
```
❌ **Poor Design** - loses semantic meaning

### Alternative 2: Use 429 Too Many Requests for Wish Limit
```
429 = Rate limiting specific code
Problem: Implies we're rate limiting, not that wishes are actually gone
```
❌ **Misleading** - confuses intent

### Alternative 3: Single POST endpoint `/api/wishes`
```
POST /api/wishes { "type": "tech", "content": "..." }
Problem: Less descriptive URLs, harder to understand what each does
```
❌ **Less Discoverable** - three separate endpoints are clearer

---

## 9. Production Considerations

### Current Design (Development)
- ✅ Static variable for wish counter
- ✅ H2 in-memory database for history
- ✅ Simple, fast, perfect for learning

### Scaling to Production

| Component | Development | Production | Migration |
|-----------|---|---|---|
| **Wish Counter** | Static variable | Redis/Database | Distributed counter |
| **History DB** | H2 In-memory | MySQL/PostgreSQL | Use JPA with MySQL dialect |
| **Authentication** | None | JWT/OAuth2 | Add Spring Security |
| **Per-User Limits** | Single global limit | Per user + per IP | Add request context |
| **Caching** | None | Redis cache | Cache history queries |

---

## Conclusion

The Genie Web Service demonstrates:

1. **Proper HTTP Semantics** - Correct methods (POST/GET) and status codes (201/400/403)
2. **Intelligent Business Logic** - Content-aware responses + forbidden wish detection
3. **Complete Audit Trail** - All wishes (passed/failed) recorded permanently
4. **Clear Error Communication** - Each HTTP code means something specific
5. **Clean Architecture** - Centralized exception handling, separated concerns

This design is both educationally sound and ready for practical use!

---

**Document Version:** 1.0  
**Date:** May 17, 2026  
**Status:** ✅ Complete Analysis

