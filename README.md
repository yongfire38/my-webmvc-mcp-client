# WebMVC MCP Client

Spring AI MCP Client with Ollama LLM 샘플 프로젝트입니다.

WebMVC MCP 서버의 Tool을 사용하여 로컬 LLM이 외부 API 데이터를 활용할 수 있도록 합니다.

## 동작 흐름

```
[사용자]
   ↓
[REST API /api/chat]
   ↓
[ChatController]
   ↓
[ChatService]
   ↓
[Ollama LLM] ←→ [MCP Client] ←→ [MCP Server (http://localhost:9090)]
   ↓                                    ↓
[응답 반환]                         [Tools: getTouristWeatherIndex, getCityInfo, getCurrentTime]
```

## 프로젝트 구조

```
my-webmvc-mcp-client/
├── pom.xml                                    # Maven 설정 (MCP Client, Ollama)
├── README.md
└── src/main/
    ├── java/com/example/client/
    │   ├── ClientApplication.java             # Main Application
    │   ├── config/
    │   │   ├── OllamaConfig.java              # Ollama API 설정
    │   │   └── SwaggerConfig.java             # Swagger 설정
    │   ├── controller/
    │   │   └── ChatController.java            # REST API 엔드포인트
    │   └── service/
    │       └── ChatService.java               # LLM + MCP Tool 통합
    └── resources/
        └── application.properties             # Ollama, MCP 서버 설정
```

## 사전 준비

### 1. Ollama 설치 및 모델 다운로드

```bash
# Ollama 설치 (https://ollama.com/download)

# 모델 다운로드 (Tool Calling 지원 모델 필요)
ollama pull qwen2.5:7b

# Ollama 서버 실행 확인
ollama serve
```

Ollama 서버가 http://localhost:11434 에서 실행 중이어야 합니다.

### 2. MCP 서버 실행

먼저 WebMVC MCP 서버를 실행해야 합니다:

```bash
cd C:\workspace-test\my-webmvc-mcp
mvn clean package
java -jar target/webmvc-mcp-0.0.1-SNAPSHOT.jar
```

서버가 http://localhost:9090 에서 실행되고 있어야 합니다.

## 빌드 및 실행

### 1. 빌드
```bash
cd C:\workspace-test\my-webmvc-mcp-client
mvn clean package
```

### 2. 실행
```bash
java -jar target/webmvc-mcp-client-0.0.1-SNAPSHOT.jar
```

클라이언트가 http://localhost:8080 에서 실행됩니다.

## 테스트

### 테스트 시나리오

다음 흐름으로 MCP Client가 정상 동작하는지 확인합니다:

1. **클라이언트에 질문** → REST API로 질문 전송
2. **로컬 LLM이 판단** → Tool 필요 여부 결정
3. **MCP 서버의 Tool 호출** → 서버에서 공공 API 데이터 조회
4. **응답 확인** → LLM이 Tool 결과를 활용해 답변 생성

### 1. 관광지 날씨 조회 테스트

```bash
# GET 방식
curl "http://localhost:8080/api/chat?message=서울 강남구 관광지 날씨 알려줘"

# POST 방식
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "제주도 관광지 TCI 지수는?"}'
```

**예상 동작**:
1. Ollama LLM이 질문 분석
2. `getCityInfo` Tool로 도시 코드 확인
3. `getTouristWeatherIndex` Tool이 필요하다고 판단
4. MCP 서버에 Tool 호출 요청
5. 공공 API에서 관광지 기후 지수 데이터 조회
6. LLM이 결과를 자연어로 응답

### 2. 시간 조회 테스트

```bash
curl "http://localhost:8080/api/chat?message=서울 시간대의 현재 시간은?"

# 또는
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "Asia/Seoul 타임존의 현재 날짜와 시간 알려줘"}'
```

**예상 동작**:
1. Ollama LLM이 질문 분석
2. `getCurrentDateTimeWithZone` Tool이 필요하다고 판단
3. MCP 서버에 Tool 호출 요청
4. 서버에서 현재 시간 조회
5. LLM이 결과를 자연어로 응답

### 3. 로그 확인

클라이언트 콘솔에서 다음 로그를 확인할 수 있습니다:

```
INFO  c.e.c.service.ChatService - User message: 서울 강남구 관광지 날씨 알려줘
INFO  c.e.c.service.ChatService - Available tools: [getTouristWeatherIndex, getTouristWeatherByDate, getCityInfo, getCurrentDateTimeWithZone]
INFO  c.e.c.service.ChatService - AI response: ...
```

## 테스트 성공 기준

✅ **성공적인 테스트**:
1. MCP Client가 서버에 연결되어 Tool 목록을 가져옴
2. 사용자 질문에 대해 LLM이 적절한 Tool을 선택
3. MCP 서버의 Tool이 호출되어 실제 데이터 반환
4. LLM이 Tool 결과를 활용하여 자연어 응답 생성

## 주요 설정

### application.properties

```properties
# Ollama LLM
spring.ai.ollama.base-url=http://localhost:11434
spring.ai.ollama.chat.options.model=qwen3-4b:Q4_K_M
spring.ai.ollama.chat.options.temperature=0.7

# MCP Client 연결 설정
spring.ai.mcp.client.sse.connections.webmvc-weather-api.url=http://localhost:9090/mcp/sse
```

### 다른 LLM 모델 사용

Ollama의 다른 모델을 사용하려면 (Tool Calling 지원 모델만 가능):

```bash
# Tool Calling 지원 모델 다운로드
ollama pull llama3.1
ollama pull mistral

# application.properties 수정
spring.ai.ollama.chat.options.model=llama3.1
```

**주의**: Tool Calling을 사용하려면 지원하는 모델(Llama 3.1+, Mistral, Qwen 등)을 사용해야 합니다.

## 트러블슈팅

### 1. "Connection refused" 오류

**원인**: MCP 서버가 실행되지 않음

**해결**:
```bash
cd C:\workspace-test\my-webmvc-mcp
java -jar target/webmvc-mcp-0.0.1-SNAPSHOT.jar
```

### 2. "Ollama not available" 오류

**원인**: Ollama 서버가 실행되지 않음

**해결**:
```bash
ollama serve
```

### 3. Tool이 호출되지 않음

**원인**: LLM이 Tool이 필요하다고 판단하지 못함

**해결**: 질문을 더 구체적으로 변경
- ❌ "날씨 어때?"
- ✅ "서울 강남구 관광지 날씨 알려줘"
- ✅ "제주도 관광지 TCI 지수는?"

## 확장 아이디어

1. **Web UI 추가**: React, Vue 등으로 채팅 인터페이스 구현
2. **대화 히스토리**: 이전 대화 내용을 기억하는 기능
3. **다중 MCP 서버**: 여러 MCP 서버 동시 연결
4. **스트리밍 응답**: SSE로 실시간 응답 스트리밍

## STDIO vs WebMVC 비교

| 항목 | STDIO MCP | WebMVC MCP (현재 방식) |
|------|-----------|----------------------|
| **Transport** | stdin/stdout | HTTP/SSE |
| **서버 실행** | 클라이언트가 시작 | 독립 실행 |
| **원격 접속** | 불가능 | 가능 |
| **다중 클라이언트** | 불가능 | 가능 |
| **배포** | 각 PC에 설치 | 서버 1대만 |

WebMVC 방식의 장점:
- 중앙 집중식 서버 관리
- 여러 클라이언트가 동시 사용 가능
- 네트워크를 통한 원격 Tool 제공
