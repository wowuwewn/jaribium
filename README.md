# 자리비움

이웃과 같은 날, 큰 가구 내놓기

![Java](https://img.shields.io/badge/Java_21-437291?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot_3.5-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![H2](https://img.shields.io/badge/H2-09476B?style=flat-square)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=flat-square&logo=docker&logoColor=white)

## 프로젝트 소개

원룸이나 빌라에서 이사할 때 침대, 책상, 장롱 같은 큰 가구는 혼자 옮기기 어렵습니다.
자리비움은 같은 지역과 시간대에 가구를 내놓으려는 주민의 신청을 모아, 함께 작업할 수 있는 일정인지 보여줍니다.

멋쟁이사자처럼 백엔드 스터디에서 배운 내용을 하나로 묶어 본 개인 학습용 프로젝트입니다.
실제 업체 매칭, 예약, 결제 기능은 없습니다.

## 주요 기능

- 회원가입, 로그인, 로그아웃
- 가구, 지역, 날짜, 시간대를 골라 반출 신청
- 지역·날짜·시간대별 신청 건수 집계
- 유효한 신청이 3건 이상이면 공동 작업 후보로 표시 (학습·시연용 임시 기준)
- 내 신청 조회와 취소, 취소한 신청은 집계에서 제외

현황은 누구나 볼 수 있고, 신청은 로그인한 회원만 할 수 있습니다. 취소는 본인의 신청만 가능합니다.

## 서비스 화면

| 신청 2건, 대기 | 신청 3건, 공동 작업 후보 |
| --- | --- |
| ![대기 상태의 현황](docs/slots-waiting.png) | ![후보로 바뀐 현황](docs/slots-candidate.png) |

| 가구 반출 신청 | 내 신청 |
| --- | --- |
| ![신청 화면](docs/apply.png) | ![내 신청 화면](docs/my-requests.png) |

## 기술 스택

| 구분 | 사용 기술 |
| --- | --- |
| 언어 | ![Java](https://img.shields.io/badge/Java_21-437291?style=flat-square&logo=openjdk&logoColor=white) ![JavaScript](https://img.shields.io/badge/JavaScript-F7DF1E?style=flat-square&logo=javascript&logoColor=black) ![HTML](https://img.shields.io/badge/HTML-E34F26?style=flat-square&logo=html5&logoColor=white) ![CSS](https://img.shields.io/badge/CSS-663399?style=flat-square&logo=css&logoColor=white) |
| 프레임워크 | ![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=flat-square&logo=springboot&logoColor=white) ![Spring Security](https://img.shields.io/badge/Spring_Security-6DB33F?style=flat-square&logo=springsecurity&logoColor=white) ![Spring Data JPA](https://img.shields.io/badge/Spring_Data_JPA-6DB33F?style=flat-square&logo=spring&logoColor=white) |
| 데이터베이스 | ![H2](https://img.shields.io/badge/H2-09476B?style=flat-square) |
| 개발 도구 | ![Gradle](https://img.shields.io/badge/Gradle-02303A?style=flat-square&logo=gradle&logoColor=white) ![JUnit 5](https://img.shields.io/badge/JUnit_5-25A162?style=flat-square&logo=junit5&logoColor=white) ![GitHub Actions](https://img.shields.io/badge/GitHub_Actions-2088FF?style=flat-square&logo=githubactions&logoColor=white) |
| 배포 환경 | ![Docker](https://img.shields.io/badge/Docker-2496ED?style=flat-square&logo=docker&logoColor=white) ![Render](https://img.shields.io/badge/Render-000000?style=flat-square&logo=render&logoColor=white) |

## 프로젝트 구조

```text
src/main
├── java/com/jaribium
│   ├── member      회원 엔티티, 가입 API
│   ├── removal     반출 일정, 신청, 집계 API
│   └── global      인증 설정, 공통 응답, 예외 처리, 시연 데이터
└── resources
    ├── static      HTML, CSS, JavaScript 화면
    └── application.yml
```

| 엔티티 | 내용 |
| --- | --- |
| `Member` | 아이디, 암호화한 비밀번호, 닉네임 |
| `RemovalSlot` | 지역, 날짜, 시간대 |
| `RemovalRequest` | 신청자, 가구, 신청 일정, 상태(`ACTIVE`, `CANCELED`) |

| 메서드 | 경로 | 설명 | 로그인 |
| --- | --- | --- | --- |
| POST | `/api/v1/members` | 회원가입 | |
| POST | `/api/v1/auth/login` | 로그인 | |
| POST | `/api/v1/auth/logout` | 로그아웃 | |
| GET | `/api/v1/members/me` | 내 정보 | 필요 |
| GET | `/api/v1/slots` | 일정별 신청 현황 | |
| POST | `/api/v1/requests` | 반출 신청 | 필요 |
| GET | `/api/v1/requests/me` | 내 신청 목록 | 필요 |
| DELETE | `/api/v1/requests/{id}` | 내 신청 취소 | 필요 |

## 실행 방법

Java 21이 필요합니다.

```bash
git clone https://github.com/wowuwewn/jaribium.git
cd jaribium
./gradlew bootRun
```

`http://localhost:8080`으로 접속합니다. 시작할 때 죽전 A구역 신청 2건이 들어가 있습니다.

테스트는 `./gradlew test`, Docker 실행은 아래와 같습니다.

```bash
docker build -t jaribium .
docker run -p 8080:8080 jaribium
```

| 환경변수 | 기본값 | 설명 |
| --- | --- | --- |
| `PORT` | `8080` | 서버 포트 |
| `DEMO_DATA` | `true` | 시연용 신청 2건 추가 여부 |

H2를 메모리 모드로 사용하므로 서버를 다시 시작하면 데이터가 초기화됩니다.

## 배포 링크

https://jaribium.onrender.com

Render 무료 플랜을 사용해 한동안 접속이 없으면 서버가 멈춥니다. 다시 켜질 때까지 몇 분 걸릴 수 있습니다.
