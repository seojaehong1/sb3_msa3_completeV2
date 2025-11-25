# MSA 프로젝트 완전 분석 문서

## 📋 목차
1. [프로젝트 개요](#프로젝트-개요)
2. [시스템 아키텍처](#시스템-아키텍처)
3. [기술 스택](#기술-스택)
4. [서비스별 상세 분석](#서비스별-상세-분석)
5. [데이터베이스 설계](#데이터베이스-설계)
6. [API 엔드포인트 상세](#api-엔드포인트-상세)
7. [메시징 아키텍처](#메시징-아키텍처)
8. [인증/인가 시스템](#인증인가-시스템)
9. [프론트엔드 구조](#프론트엔드-구조)
10. [배포 및 운영](#배포-및-운영)
11. [코드 구조 및 패턴](#코드-구조-및-패턴)

---

## 프로젝트 개요

### 프로젝트명
**Spring Boot 3.1.5 기반 MSA (Microservices Architecture) 카페 주문 관리 시스템**

### 프로젝트 목적
- 마이크로서비스 아키텍처 패턴 학습 및 구현
- 서비스 디스커버리 (Eureka) 구현
- API Gateway 패턴 구현
- 이벤트 기반 비동기 통신 (RabbitMQ) 구현
- Kubernetes 배포 및 운영

### 프로젝트 구조
```
sb3_msa3_complete/
├── gateway-service/      # API Gateway (포트: 8000)
├── eureka-server/        # 서비스 디스커버리 (포트: 8761)
├── product-service/      # 상품 관리 서비스 (포트: 8001)
├── order-service/        # 주문 관리 서비스 (포트: 8002)
├── board-service/        # 게시판 서비스 (포트: 8003)
├── k8s/                  # Kubernetes 배포 파일
├── docs/                 # 프로젝트 문서
├── build.gradle          # 루트 빌드 설정
└── settings.gradle       # 프로젝트 설정
```

---

## 시스템 아키텍처

### 전체 아키텍처 다이어그램

```
┌─────────────────────────────────────────────────────────────┐
│                        Client Layer                          │
│                    (웹 브라우저, 모바일 앱)                    │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────┐
│                    Gateway Service (8000)                   │
│  ┌──────────────────────────────────────────────────────┐  │
│  │  Spring Cloud Gateway (WebFlux)                      │  │
│  │  - 라우팅 및 로드 밸런싱                               │  │
│  │  - JWT 인증/인가                                       │  │
│  │  - Thymeleaf 프론트엔드                                │  │
│  └──────────────────────────────────────────────────────┘  │
└────────────────────────┬────────────────────────────────────┘
                         │
         ┌───────────────┼───────────────┐
         │               │               │
         ▼               ▼               ▼
┌──────────────┐ ┌──────────────┐ ┌──────────────┐
│   Eureka     │ │   Product    │ │    Order     │
│   Server     │ │   Service    │ │   Service    │
│   (8761)     │ │   (8001)     │ │   (8002)     │
└──────────────┘ └──────────────┘ └──────────────┘
                         │               │
                         │               │
                         ▼               ▼
                    ┌─────────────────────────┐
                    │      RabbitMQ           │
                    │   (비동기 메시징)        │
                    └─────────────────────────┘
                         │
                         ▼
                    ┌──────────────┐
                    │   Product    │
                    │   Service    │
                    │ (재고 감소)   │
                    └──────────────┘
```

### 서비스 간 통신 흐름

1. **동기 통신 (REST API)**
   - Gateway → 각 마이크로서비스
   - 클라이언트 → Gateway → 서비스

2. **비동기 통신 (RabbitMQ)**
   - Order Service → RabbitMQ → Product Service
   - 이벤트: `order.created`, `order.status.changed`

---

## 기술 스택

### Backend
- **Spring Boot**: 3.1.5
- **Spring Cloud**: 2022.0.4
- **JDK**: 17
- **Gradle**: 8.8
- **Spring Cloud Gateway**: API Gateway (WebFlux 기반)
- **Netflix Eureka**: 서비스 디스커버리
- **Spring AMQP**: RabbitMQ 통신
- **Spring Data JPA**: 데이터 접근 계층
- **H2 Database**: 인메모리 데이터베이스
- **JWT (jjwt)**: 인증 토큰 (0.11.5)
- **BCrypt**: 비밀번호 암호화
- **Lombok**: 보일러플레이트 코드 제거
- **Thymeleaf**: 서버 사이드 템플릿 엔진

### Frontend
- **Thymeleaf**: 서버 사이드 렌더링
- **Bootstrap 5**: UI 프레임워크
- **JavaScript**: 클라이언트 사이드 로직

### Infrastructure
- **Docker**: 컨테이너화
- **Kubernetes**: 오케스트레이션
- **RabbitMQ**: 메시지 브로커

---

## 서비스별 상세 분석

### 1. Gateway Service (포트: 8000)

#### 역할
- 모든 외부 요청의 단일 진입점
- 서비스 라우팅 및 로드 밸런싱
- 인증/인가 처리 (JWT)
- 프론트엔드 UI 제공

#### 주요 기능

**1.1 인증/인가**
- JWT 기반 토큰 인증
- BCrypt 비밀번호 암호화
- 역할 기반 접근 제어 (USER, ADMIN)
- 인터셉터를 통한 인증 처리

**1.2 라우팅 설정**
```properties
# 명시적 라우팅
/api/menus/** → PRODUCT-SERVICE
/api/orders/** → ORDER-SERVICE
/api/posts/** → BOARD-SERVICE

# 자동 라우팅 (Discovery Locator)
/{service-id}/** → 자동 라우팅
```

**1.3 프론트엔드 페이지**
- `/` - 메인 페이지 (index.html)
- `/menu` - 메뉴 페이지
- `/order` - 주문 페이지
- `/myorders` - 내 주문 목록
- `/login` - 로그인 페이지
- `/register` - 회원가입 페이지
- `/admin` - 관리자 페이지

#### 주요 클래스

**AuthController**
- `POST /api/auth/login` - 로그인
- `POST /api/auth/register` - 회원가입

**HomeController**
- 프론트엔드 페이지 라우팅

**JwtUtil**
- JWT 토큰 생성/검증
- 토큰 만료 시간 관리

**AuthInterceptor**
- JWT 토큰 검증
- 인증되지 않은 요청 차단

**AdminInterceptor**
- 관리자 권한 검증

#### 설정 파일
- `application.properties`: Gateway 라우팅, Eureka, JWT 설정
- `build.gradle`: Spring Cloud Gateway, WebFlux, JWT 의존성

---

### 2. Eureka Server (포트: 8761)

#### 역할
- 서비스 디스커버리
- 서비스 등록/관리
- 헬스 체크

#### 설정
```properties
server.port=8761
spring.application.name=eureka-server
eureka.client.register-with-eureka=false
eureka.client.fetch-registry=false
```

#### 작동 방식
1. 각 마이크로서비스가 시작 시 Eureka에 자신을 등록
2. 주기적으로 하트비트 전송
3. Gateway가 Eureka에서 서비스 목록 조회
4. 동적으로 서비스 호출

---

### 3. Product Service (포트: 8001)

#### 역할
- 상품(메뉴) 관리
- 재고 관리
- 주문 이벤트 수신 및 재고 감소

#### 주요 기능

**3.1 상품 CRUD**
- 상품 목록 조회
- 상품 상세 조회
- 상품 생성/수정/삭제
- 카테고리별 상품 조회
- 재고 있는 상품 조회
- 재고 수정

**3.2 이벤트 처리**
- `order.created` 이벤트 수신
- 주문 항목에 따라 재고 자동 감소
- 재고 부족 시 경고 로그

#### 주요 클래스

**ProductController**
```java
GET    /api/products              - 전체 상품 조회
GET    /api/products/{id}         - 상품 상세 조회
POST   /api/products              - 상품 생성
PUT    /api/products/{id}         - 상품 수정
DELETE /api/products/{id}         - 상품 삭제
GET    /api/products/category/{id} - 카테고리별 조회
GET    /api/products/available    - 재고 있는 상품 조회
PATCH  /api/products/{id}/stock   - 재고 수정
```

**OrderMessageConsumer**
- RabbitMQ에서 `order.created` 이벤트 수신
- 주문 항목별로 재고 감소 처리

**Product 엔티티**
```java
- id: Long
- name: String
- description: String
- price: Double
- stock: Integer
- preparationTime: Integer
- category: Category (ManyToOne)
```

#### 초기 데이터
- `data.sql`: 20개의 메뉴 데이터 (커피, 라떼, 에이드, 차 등)

---

### 4. Order Service (포트: 8002)

#### 역할
- 주문 관리
- 주문 상태 추적
- 이벤트 발행

#### 주요 기능

**4.1 주문 관리**
- 주문 생성
- 주문 조회 (전체, ID, 사용자별, 상태별, 오늘 주문)
- 주문 상태 변경
- 주문 취소
- 주문 삭제

**4.2 주문 상태**
```java
enum OrderStatus {
    PENDING,      // 대기 중
    PREPARING,    // 조리 중
    READY,        // 준비 완료
    COMPLETED,    // 완료
    CANCELLED     // 취소
}
```

**4.3 이벤트 발행**
- 주문 생성 시: `order.created` 이벤트 발행
- 주문 상태 변경 시: `order.status.changed` 이벤트 발행

#### 주요 클래스

**OrderController**
```java
GET    /api/orders                - 전체 주문 조회
GET    /api/orders/{id}           - 주문 상세 조회
GET    /api/orders/user/{userId}  - 사용자별 주문 조회
GET    /api/orders/status/{status} - 상태별 주문 조회
GET    /api/orders/today          - 오늘 주문 조회
GET    /api/orders/active         - 준비 중인 주문 조회
POST   /api/orders                - 주문 생성
PATCH  /api/orders/{id}/status    - 주문 상태 변경
DELETE /api/orders/{id}/cancel    - 주문 취소
DELETE /api/orders/{id}           - 주문 삭제
```

**OrderService**
- 주문 비즈니스 로직 처리
- 주문 아이템 검증
- 총액 및 예상 완료 시간 계산
- 상태 전환 검증

**OrderMessageProducer**
- RabbitMQ로 이벤트 발행
- `order.created`: 주문 생성 이벤트
- `order.status.changed`: 주문 상태 변경 이벤트

**Order 엔티티**
```java
- id: Long
- userId: Long
- customerName: String
- customerEmail: String
- orderItems: List<OrderItem>
- totalPrice: Integer
- orderDate: LocalDateTime
- expectedCompletionTime: LocalDateTime
- totalPreparationTime: Integer
- status: OrderStatus
- completedAt: LocalDateTime
- memo: String
```

**OrderItem 엔티티**
```java
- id: Long
- order: Order (ManyToOne)
- menuId: Long
- menuName: String
- menuCode: String
- price: Integer
- quantity: Integer
- preparationTime: Integer
- temperature: String
- options: String
```

---

### 5. Board Service (포트: 8003)

#### 역할
- 게시판 관리
- 게시글 CRUD
- 댓글 기능

#### 주요 기능

**5.1 게시글 관리**
- 게시글 목록 조회 (페이징)
- 게시글 상세 조회
- 게시글 생성/수정/삭제

**5.2 댓글 관리**
- 댓글 생성/수정/삭제

#### 주요 클래스

**PostController**
```java
GET    /api/posts      - 게시글 목록 (페이징)
GET    /api/posts/{id} - 게시글 상세
POST   /api/posts      - 게시글 생성
PUT    /api/posts/{id} - 게시글 수정
DELETE /api/posts/{id} - 게시글 삭제
```

**CommentController**
- 댓글 CRUD API

**Post 엔티티**
```java
- id: Long
- title: String
- content: String
- createdAt: LocalDateTime
- updatedAt: LocalDateTime
- comments: List<Comment>
```

**Comment 엔티티**
```java
- id: Long
- post: Post (ManyToOne)
- content: String
- createdAt: LocalDateTime
- updatedAt: LocalDateTime
```

---

## 데이터베이스 설계

### Database per Service 패턴
각 마이크로서비스는 독립적인 데이터베이스를 가집니다.

### 1. Gateway Service DB (H2)
**users 테이블**
```sql
- id: BIGINT (PK)
- username: VARCHAR (UNIQUE, NOT NULL)
- password: VARCHAR (NOT NULL)
- email: VARCHAR (NOT NULL)
- role: VARCHAR (기본값: 'USER')
```

### 2. Product Service DB (H2)
**PRODUCTS 테이블**
```sql
- id: BIGINT (PK)
- name: VARCHAR
- description: VARCHAR
- price: DOUBLE
- stock: INTEGER
- preparation_time: INTEGER
- category_id: BIGINT (FK)
```

**CATEGORY 테이블**
```sql
- id: BIGINT (PK)
- name: VARCHAR
- type: VARCHAR
- description: VARCHAR
```

**MENU 테이블** (초기 데이터)
```sql
- id: BIGINT (PK)
- menu_code: VARCHAR
- name: VARCHAR
- category: VARCHAR
- price: INTEGER
- capacity: VARCHAR
- allergy_info: VARCHAR
- description: VARCHAR
- stock: INTEGER
- temperature: VARCHAR
- available: BOOLEAN
- preparation_time: INTEGER
```

### 3. Order Service DB (H2)
**ORDERS 테이블**
```sql
- id: BIGINT (PK)
- user_id: BIGINT (NOT NULL)
- customer_name: VARCHAR(100) (NOT NULL)
- customer_email: VARCHAR(100) (NOT NULL)
- total_price: INT (NOT NULL, DEFAULT 0)
- order_date: TIMESTAMP (NOT NULL)
- expected_completion_time: TIMESTAMP (NOT NULL)
- total_preparation_time: INT (NOT NULL, DEFAULT 0)
- status: VARCHAR(20) (NOT NULL)
- completed_at: TIMESTAMP
- memo: VARCHAR(500)
```

**ORDER_ITEMS 테이블**
```sql
- id: BIGINT (PK)
- order_id: BIGINT (NOT NULL, FK)
- menu_id: BIGINT (NOT NULL)
- menu_name: VARCHAR(100) (NOT NULL)
- menu_code: VARCHAR(20)
- price: INT (NOT NULL)
- quantity: INT (NOT NULL)
- preparation_time: INT (NOT NULL)
- temperature: VARCHAR(10)
- options: VARCHAR(200)
```

### 4. Board Service DB (H2)
**POST 테이블**
```sql
- id: BIGINT (PK)
- title: VARCHAR (NOT NULL)
- content: TEXT (NOT NULL)
- created_at: TIMESTAMP
- updated_at: TIMESTAMP
```

**COMMENT 테이블**
```sql
- id: BIGINT (PK)
- post_id: BIGINT (FK)
- content: VARCHAR
- created_at: TIMESTAMP
- updated_at: TIMESTAMP
```

---

## API 엔드포인트 상세

### Gateway Service (8000)

#### 인증 API
```
POST /api/auth/login
Request: { "username": "string", "password": "string" }
Response: { "token": "string", "username": "string", "role": "string" }

POST /api/auth/register
Request: { "username": "string", "password": "string", "email": "string" }
Response: 200 OK
```

### Product Service (8001)

#### 상품 API
```
GET    /api/products
GET    /api/products/{id}
POST   /api/products
PUT    /api/products/{id}
DELETE /api/products/{id}
GET    /api/products/category/{categoryId}
GET    /api/products/available
PATCH  /api/products/{id}/stock
```

### Order Service (8002)

#### 주문 API
```
GET    /api/orders
GET    /api/orders/{id}
GET    /api/orders/user/{userId}
GET    /api/orders/status/{status}
GET    /api/orders/today
GET    /api/orders/active
POST   /api/orders
PATCH  /api/orders/{id}/status?status={status}
DELETE /api/orders/{id}/cancel
DELETE /api/orders/{id}
```

#### 주문 생성 요청 예시
```json
{
  "userId": 1,
  "customerName": "홍길동",
  "customerEmail": "hong@example.com",
  "memo": "요청사항",
  "items": [
    {
      "menuId": 1,
      "menuName": "아메리카노",
      "menuCode": "cof-001",
      "price": 2500,
      "quantity": 2,
      "preparationTime": 3,
      "temperature": "HOT",
      "options": null
    }
  ]
}
```

### Board Service (8003)

#### 게시글 API
```
GET    /api/posts?page=0
GET    /api/posts/{id}
POST   /api/posts
PUT    /api/posts/{id}
DELETE /api/posts/{id}
```

---

## 메시징 아키텍처

### RabbitMQ 구조

#### Exchange
- **이름**: `coffee-shop-exchange`
- **타입**: DirectExchange

#### Queue
1. **order.created**
   - 라우팅 키: `order.created`
   - Consumer: Product Service
   - 용도: 주문 생성 시 재고 감소

2. **order.status.changed**
   - 라우팅 키: `order.status.changed`
   - 용도: 주문 상태 변경 알림

3. **inventory.updated**
   - 라우팅 키: `inventory.updated`
   - 용도: 재고 업데이트 알림

### 메시지 흐름

#### 1. 주문 생성 이벤트
```
Order Service (Producer)
  ↓
RabbitMQ Exchange (coffee-shop-exchange)
  ↓ (routing key: order.created)
Queue (order.created)
  ↓
Product Service (Consumer)
  ↓
재고 감소 처리
```

#### 2. 주문 상태 변경 이벤트
```
Order Service (Producer)
  ↓
RabbitMQ Exchange
  ↓ (routing key: order.status.changed)
Queue (order.status.changed)
  ↓
(향후 다른 서비스에서 구독 가능)
```

### 메시지 구조

#### order.created 이벤트
```json
{
  "id": 1,
  "userId": 1,
  "customerName": "홍길동",
  "customerEmail": "hong@example.com",
  "orderDate": "2024-01-15T10:30:00",
  "status": "PENDING",
  "orderItems": [
    {
      "id": 1,
      "menuId": 1,
      "menuName": "아메리카노",
      "quantity": 2,
      "price": 2500,
      "preparationTime": 3
    }
  ]
}
```

---

## 인증/인가 시스템

### 인증 플로우

```
1. 클라이언트 → POST /api/auth/login
   { "username": "admin", "password": "admin123" }

2. Gateway Service
   - BCrypt로 비밀번호 검증
   - JWT 토큰 생성
   - 토큰 반환

3. 클라이언트
   - 토큰을 로컬 스토리지에 저장
   - 이후 요청에 Authorization 헤더 포함

4. Gateway Service (인터셉터)
   - Authorization 헤더에서 토큰 추출
   - JWT 검증
   - 인증 실패 시 401 반환
```

### JWT 토큰 구조
- **알고리즘**: HS256
- **만료 시간**: 86400000ms (24시간)
- **시크릿 키**: `your-256-bit-secret-key-here-must-be-at-least-32-characters-long-for-security`

### 역할 기반 접근 제어
- **USER**: 일반 사용자
- **ADMIN**: 관리자 (AdminInterceptor로 보호)

### 테스트 계정
```
관리자:
- username: admin
- password: admin123
- role: ADMIN

일반 사용자:
- username: user1
- password: user123
- role: USER

- username: user2
- password: user123
- role: USER
```

---

## 프론트엔드 구조

### 템플릿 파일 위치
```
gateway-service/src/main/resources/templates/
├── index.html      - 메인 페이지
├── menu.html       - 메뉴 페이지
├── order.html      - 주문 페이지
├── myorders.html   - 내 주문 목록
├── login.html      - 로그인 페이지
├── register.html   - 회원가입 페이지
└── admin.html      - 관리자 페이지
```

### 정적 리소스
```
gateway-service/src/main/resources/static/
├── css/            - CSS 파일
└── js/             - JavaScript 파일
```

### 주요 기능
- Thymeleaf 템플릿 엔진 사용
- Bootstrap 5 UI 프레임워크
- JavaScript로 API 호출
- JWT 토큰을 로컬 스토리지에 저장
- Axios 또는 Fetch API로 REST API 호출

---

## 배포 및 운영

### Kubernetes 배포 파일
```
k8s/
├── gateway-deployment.yaml
├── eureka-deployment.yaml
├── product-deployment.yaml
├── order-deployment.yaml
├── board-deployment.yaml
└── rabbitmq-deployment.yaml
```

### Docker 파일
각 서비스에 `Dockerfile` 포함

### 로컬 실행 방법

#### 1. Eureka Server 실행
```bash
cd eureka-server
../gradlew bootRun
```

#### 2. RabbitMQ 실행 (Docker)
```bash
docker run -d --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:3-management
```

#### 3. 각 서비스 실행
```bash
# Product Service
cd product-service
../gradlew bootRun

# Order Service
cd order-service
../gradlew bootRun

# Board Service
cd board-service
../gradlew bootRun

# Gateway Service
cd gateway-service
../gradlew bootRun
```

#### 4. 접속
- Gateway: http://localhost:8000
- Eureka Dashboard: http://localhost:8761
- RabbitMQ Management: http://localhost:15672 (guest/guest)

---

## 코드 구조 및 패턴

### 프로젝트 구조 패턴

#### Gateway Service
```
gateway-service/
├── config/
│   ├── CorsConfig.java          - CORS 설정
│   ├── WebConfig.java            - Web 설정
│   ├── DataInitializer.java     - 초기 데이터 설정
│   └── H2ConsoleServer.java     - H2 콘솔 설정
├── controller/
│   ├── HomeController.java      - 프론트엔드 라우팅
│   ├── AuthController.java      - 인증 API
│   ├── AdminController.java     - 관리자 API
│   └── H2ConsoleController.java - H2 콘솔
├── dto/
│   ├── LoginRequest.java
│   ├── LoginResponse.java
│   └── RegisterRequest.java
├── entity/
│   └── User.java
├── interceptor/
│   ├── AuthInterceptor.java     - 인증 인터셉터
│   └── AdminInterceptor.java    - 관리자 인터셉터
├── repository/
│   └── UserRepository.java
├── service/
│   └── AuthService.java
└── util/
    └── JwtUtil.java              - JWT 유틸리티
```

#### Product Service
```
product-service/
├── config/
│   ├── RabbitMQConfig.java      - RabbitMQ 설정
│   └── WebConfig.java
├── controller/
│   ├── ProductController.java
│   ├── MenuController.java
│   └── CategoryController.java
├── messaging/
│   ├── OrderMessageConsumer.java - 이벤트 수신
│   ├── OrderDTO.java
│   └── OrderItemDTO.java
├── model/
│   ├── Product.java
│   ├── Menu.java
│   ├── Category.java
│   └── Temperature.java
├── repository/
│   ├── ProductRepository.java
│   ├── MenuRepository.java
│   └── CategoryRepository.java
└── service/
    └── MenuService.java
```

#### Order Service
```
order-service/
├── config/
│   ├── RabbitMQConfig.java      - RabbitMQ 설정
│   ├── RestTemplateConfig.java
│   └── WebConfig.java
├── controller/
│   └── OrderController.java
├── dto/
│   ├── OrderCreateRequest.java
│   └── OrderItemRequest.java
├── messaging/
│   └── OrderMessageProducer.java - 이벤트 발행
├── model/
│   ├── Order.java
│   ├── OrderItem.java
│   ├── OrderStatus.java
│   └── Store.java
├── repository/
│   ├── OrderRepository.java
│   ├── OrderItemRepository.java
│   └── StoreRepository.java
└── service/
    └── OrderService.java
```

#### Board Service
```
board-service/
├── config/
│   └── DataInitializer.java
├── controller/
│   ├── PostController.java
│   └── CommentController.java
├── dto/
│   └── CommentDto.java
├── entity/
│   ├── Post.java
│   └── Comment.java
├── repository/
│   ├── PostRepository.java
│   └── CommentRepository.java
└── service/
    ├── PostService.java
    └── CommentService.java
```

### 주요 디자인 패턴

1. **Repository Pattern**: 데이터 접근 계층 분리
2. **Service Layer Pattern**: 비즈니스 로직 분리
3. **DTO Pattern**: 데이터 전송 객체 사용
4. **Interceptor Pattern**: 인증/인가 처리
5. **Event-Driven Pattern**: RabbitMQ를 통한 이벤트 기반 통신

### 의존성 관리

#### 루트 build.gradle
- 공통 의존성 정의
- Spring Boot 3.1.5
- Spring Cloud 2022.0.4
- JDK 17

#### 서비스별 build.gradle
- 서비스별 특화 의존성
- Gateway: Spring Cloud Gateway, WebFlux, JWT
- Product/Order: Spring AMQP (RabbitMQ)
- 모든 서비스: Eureka Client

---

## 주요 기능 상세

### 1. 주문 생성 플로우

```
1. 클라이언트 → Gateway → Order Service
   POST /api/orders

2. Order Service
   - 주문 검증
   - 주문 저장
   - 총액 및 예상 완료 시간 계산
   - RabbitMQ로 이벤트 발행 (order.created)

3. Product Service (비동기)
   - order.created 이벤트 수신
   - 주문 항목별 재고 감소
   - 재고 업데이트

4. Order Service
   - 주문 정보 반환
```

### 2. 재고 관리

- 주문 생성 시 자동 재고 감소
- 재고 부족 시 경고 로그
- 재고 수정 API 제공

### 3. 주문 상태 관리

- 상태 전환 검증 (canTransitionTo)
- 완료된 주문은 취소 불가
- 상태 변경 시 이벤트 발행

### 4. 인증/인가

- JWT 토큰 기반 인증
- 인터셉터를 통한 자동 검증
- 역할 기반 접근 제어

---

## 설정 파일 상세

### Gateway Service (application.properties)
```properties
server.port=8000
spring.application.name=gateway-service
spring.main.web-application-type=reactive

# Eureka
eureka.client.service-url.defaultZone=http://localhost:8761/eureka/

# Gateway Routes
spring.cloud.gateway.routes[0].id=product-service
spring.cloud.gateway.routes[0].uri=lb://PRODUCT-SERVICE
spring.cloud.gateway.routes[0].predicates[0]=Path=/api/menus/**

# JWT
jwt.secret=your-256-bit-secret-key-here-must-be-at-least-32-characters-long-for-security
jwt.expiration=86400000

# H2 Database
spring.datasource.url=jdbc:h2:mem:gatewaydb
```

### Product Service (application.properties)
```properties
server.port=8001
spring.application.name=product-service

# H2 Database
spring.datasource.url=jdbc:h2:mem:productdb
spring.jpa.hibernate.ddl-auto=create
spring.sql.init.mode=always
spring.sql.init.data-locations=classpath:data.sql

# Eureka
eureka.client.service-url.defaultZone=http://localhost:8761/eureka/
```

### Order Service (application.properties)
```properties
server.port=8002
spring.application.name=order-service

# H2 Database
spring.datasource.url=jdbc:h2:mem:orderdb
spring.jpa.hibernate.ddl-auto=update

# Eureka
eureka.client.service-url.defaultZone=http://localhost:8761/eureka/
```

### Board Service (application.properties)
```properties
server.port=8003
spring.application.name=board-service

# H2 Database
spring.datasource.url=jdbc:h2:mem:boarddb
spring.jpa.hibernate.ddl-auto=update

# Eureka
eureka.client.service-url.defaultZone=http://localhost:8761/eureka/
```

---

## 향후 개선 사항

### 현재 구현된 기능
✅ MSA 아키텍처 기본 구조
✅ 서비스 디스커버리 (Eureka)
✅ API Gateway (Spring Cloud Gateway)
✅ 이벤트 기반 통신 (RabbitMQ)
✅ JWT 인증/인가
✅ Database per Service 패턴
✅ Kubernetes 배포 파일

### 개선 가능한 영역
1. **분산 추적**: Zipkin 또는 Jaeger 도입
2. **중앙화된 로깅**: ELK Stack 또는 Loki
3. **서킷 브레이커**: Resilience4j 도입
4. **Config Server**: 중앙화된 설정 관리
5. **인증 서비스 분리**: 별도의 Auth Service
6. **API 버전 관리**: API 버전별 라우팅
7. **모니터링**: Prometheus + Grafana
8. **테스트**: 단위 테스트, 통합 테스트 추가

---

## 문제 해결 가이드

### 자주 발생하는 문제

1. **서비스가 Eureka에 등록되지 않음**
   - Eureka Server가 실행 중인지 확인
   - `eureka.client.service-url.defaultZone` 설정 확인

2. **RabbitMQ 연결 실패**
   - RabbitMQ가 실행 중인지 확인
   - 포트 5672가 열려있는지 확인

3. **JWT 토큰 검증 실패**
   - 시크릿 키가 일치하는지 확인
   - 토큰 만료 시간 확인

4. **Gateway 라우팅 실패**
   - 서비스가 Eureka에 등록되어 있는지 확인
   - 라우팅 경로 설정 확인

---

## 결론

이 프로젝트는 **Spring Boot 3.1.5 기반의 완전한 MSA 아키텍처**를 구현한 카페 주문 관리 시스템입니다. 

### 핵심 특징
- ✅ 독립적인 마이크로서비스 (Gateway, Product, Order, Board)
- ✅ 서비스 디스커버리 (Eureka)
- ✅ API Gateway 패턴
- ✅ 이벤트 기반 비동기 통신 (RabbitMQ)
- ✅ JWT 인증/인가
- ✅ Database per Service 패턴
- ✅ Kubernetes 배포 지원

### 기술적 하이라이트
- WebFlux 기반 비동기 Gateway
- RabbitMQ를 통한 느슨한 결합
- 이벤트 기반 아키텍처
- 역할 기반 접근 제어

이 문서는 프로젝트의 모든 측면을 상세히 다루고 있으며, 다른 AI나 개발자가 프로젝트를 완전히 이해하고 확장할 수 있도록 설계되었습니다.

