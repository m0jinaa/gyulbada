# GyulBada

> 산지 농산물 판매 과정의 **주문 → 무통장 입금 확인 → 포장 → 운송장 등록 → 배송 관리** 흐름을 하나의 서비스로 연결하는 프로젝트입니다.

GyulBada는 농산물 판매자가 주문과 배송을 보다 일관된 흐름으로 관리하고, 구매자는 자신의 주문·결제·배송 상태를 확인할 수 있도록 만드는 개인 프로젝트입니다. 단순 CRUD보다 **주문 당시 데이터 보존, 결제와 배송 상태의 분리, 다중 배송지, 부분배송, 판매자 운영 흐름**을 직접 설계하는 데 초점을 두고 있습니다.

> 현재 개발 중인 프로젝트입니다. 아래의 `완료` / `진행 예정` 표시는 실제 구현 상태에 맞춰 계속 갱신합니다.

---

## 1. 주요 기능

### Buyer

- [x] 상품 조회
- [x] 연락처 등록 / 조회 / 삭제
- [x] 주문 생성
- [x] 한 주문에 여러 주문상세 및 여러 배송지 처리
- [x] 내 주문 목록 조회
- [x] 내 주문 단건 조회
- [x] 주문 결제 상태 / 상세별 배송 상태 조회
- [ ] 주문 취소 정책 및 API
- [ ] 운송장 / 배송정보 조회 완성

### Owner

- [x] 상품 등록 / 수정 / 삭제 및 판매 권한 검증
- [x] 결제관리 목록 DTO / 조회 API 구현
- [x] 결제관리 API 최종 Swagger 검증
- [x] 입금 확인 (`WAITING → PAID`)
- [x] 입금 확인 시 주문상세 배송준비 전환 (`WAITING → PREPARING`)
- [ ] 배송준비 목록 조회
- [ ] 상품별 포장 필요 수량 집계
- [ ] 운송장 등록
- [ ] 부분배송 / 전체배송 처리
- [ ] Store 정보 / 발신지 / 입금계좌 / 배송정책 관리

---

## 2. 핵심 도메인

```text
User
 ├─ Buyer
 └─ Owner

Store
 └─ Product

Jumun (주문 헤더)
 └─ JumunDetail (상품 / 수취인 / 배송지 단위)
      └─ ShippingInfo (실제 운송장 / 발송 단위)
```

### 결제와 배송 상태를 분리한 이유

결제 상태는 주문 전체에 적용되지만, 배송은 한 주문 안에서도 배송지나 상품별로 서로 다른 진행 상태를 가질 수 있습니다. 그래서 두 상태를 별도로 관리합니다.

```text
PaymentState
WAITING → PAID
        ↘ CANCELLED
```

```text
ShippingState
WAITING → PREPARING → PARTIAL_SHIPPING → SHIPPING → DELIVERED
                       ↘                         ↘
                         (상황에 따라 CANCELLED)
```

- `PaymentState` → `Jumun`
- `ShippingState` → `JumunDetail`

---

## 3. 주요 설계 결정

### 3.1 주문 당시 상품 가격 보존

상품의 현재 가격을 과거 주문 금액 계산에 사용하면, 상품 가격이 변경될 때 과거 주문 금액도 달라지는 문제가 생깁니다.

따라서 주문 생성 시 현재 상품 가격을 `JumunDetail.price`에 복사해 **주문 당시 가격을 스냅샷으로 보존**합니다.

```text
Product.price = 현재 판매 가격
JumunDetail.price = 해당 주문이 생성된 시점의 가격
```

구매자의 과거 주문 조회와 판매자의 결제금액 계산은 `JumunDetail.price`를 사용합니다.

### 3.2 목록과 상세 응답 분리

주문 목록에 모든 주문상세를 포함하지 않고, 목록에서는 대표 상품과 총 수량 등 최소 정보만 전달합니다.

```text
주문 목록
→ JumunListResponseDto

주문 단건
→ JumunResponseDto
   └─ List<JumunDetailResponseDto>
```

### 3.3 주문상세 일괄 조회

주문 목록마다 주문상세를 개별 조회하면 `1 + N` 쿼리가 발생할 수 있기 때문에, 주문 ID들을 모아 한 번에 상세를 조회한 뒤 주문 ID별로 grouping합니다.

```text
주문 목록 조회 1회
+ 주문상세 IN 조회 1회
→ Service에서 jumunId 기준 grouping
```

### 3.4 부분배송

하나의 주문상세 수량이 여러 박스로 출고될 수 있기 때문에 `ShippingInfo`는 실제 발송 단위를 표현하도록 확장할 예정입니다.

```text
JumunDetail amount = 3

ShippingInfo #1 amount = 1
ShippingInfo #2 amount = 2

누적 발송수량 = 3 → SHIPPING
누적 발송수량 < 3 → PARTIAL_SHIPPING
```

서로 다른 주문상세를 한 박스에 합포장해야 하는 요구가 실제로 생기면 `Shipment + ShipmentItem` 구조를 별도로 검토합니다.

---

## 4. 기술 스택

### Backend

- Java 17
- Spring Boot 3.3
- Spring Security
- JWT
- OAuth2 Client
- Spring Data JPA / Hibernate
- MySQL 8
- Swagger / OpenAPI
- Gradle

### Infra / Deployment — 계획 포함

- Jenkins
- Docker / Docker Compose
- Nginx
- AWS EC2
- AWS RDS MySQL
- Flyway
- Spring Boot Actuator

### Tools

- Cursor / IntelliJ
- Git / GitHub
- Postman / Swagger UI

---

## 5. API 구조 예시

### Buyer

```http
POST /jumun
GET  /jumun
GET  /jumun/{jumunId}
```

### Owner - Payment

```http
GET   /owner/jumun/payment
GET   /owner/jumun/payment?paymentState=WAITING
GET   /owner/jumun/payment?paymentState=PAID
PATCH /owner/jumun/{jumunId}/payment/confirm     # 예정
```

### Owner - Shipping

```http
GET  /owner/jumun/shipping                       # 예정
GET  /owner/jumun/shipping/summary               # 예정
POST /owner/jumun-details/{detailId}/shipments   # 예정
```

API의 최종 경로와 응답 구조는 기능 구현 과정에서 변경될 수 있습니다.

---

## 6. 프로젝트에서 중요하게 보는 규칙

- 클라이언트가 보낸 가격을 최종 주문 가격으로 신뢰하지 않습니다.
- 구매자는 자신의 주문만 조회할 수 있습니다.
- 판매자는 자신의 Store에 속한 상품/주문만 관리하도록 확장할 예정입니다.
- 결제와 배송의 상태 책임을 분리합니다.
- 주문 당시 가격처럼 과거 주문에 필요한 값은 스냅샷으로 보존합니다.
- 주문 + 주문상세, 결제상태 + 배송상태, 운송장 + 배송상태처럼 함께 성공해야 하는 변경은 트랜잭션으로 묶습니다.
- 목록 API에서 불필요한 상세 전체를 내려주지 않습니다.
- 빈 목록은 오류가 아니라 `200 OK + []`로 처리합니다.

---

## 7. Local Setup

### Requirements

- JDK 17
- MySQL 8.x

### Secret 설정

실제 비밀값이 포함된 설정 파일은 Git에 올리지 않습니다.

예시:

```yaml
# application-secret.yml.example
spring:
  datasource:
    username: DB_USERNAME
    password: DB_PASSWORD
```

실제 `application-secret.yml`은 `.gitignore`에 포함합니다.

### Run

Windows:

```bash
gradlew.bat bootRun
```

Linux / macOS:

```bash
./gradlew bootRun
```
---

## 8. Test Strategy

핵심 비즈니스 규칙부터 자동 테스트를 추가할 예정입니다.

우선순위:

1. 주문 생성과 전체 rollback
2. 주문 당시 가격 스냅샷
3. 본인/타 사용자 주문 접근 권한
4. 입금 확인 상태 전이
5. 운송장 누적 수량 및 부분배송
6. Owner / Store 소유권 검증

테스트 계층:

```text
Service Unit Test       → JUnit5 + Mockito
Repository Test         → @DataJpaTest
Controller Test         → @WebMvcTest + MockMvc
Integration Test        → @SpringBootTest (+ Testcontainers 검토)
Deployment Smoke Test   → Jenkins 배포 후 핵심 API 확인
```

---

## 9. Jenkins CI/CD 계획

목표 흐름:

```text
Git Push / Merge
  ↓
Jenkins Checkout
  ↓
Backend Test / Build
  ↓
Frontend Test / Build
  ↓
Docker Image Build
  ↓
Registry Push
  ↓
SSH Deploy to EC2
  ↓
Flyway Migration
  ↓
Health Check
  ↓
실패 시 이전 Image Tag로 Rollback
```

Spring Boot는 `8080`, Jenkins는 `8081` 또는 `9090` 등 별도 포트를 사용해 충돌을 피할 예정입니다.

---
