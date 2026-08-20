# Spring Boot Multi-Module Project & Learning Guide

본 프로젝트는 **Gradle 기반의 Spring Boot 멀티 모듈(Multi-Module) 아키텍처**를 구축하고, 각 모듈 간의 의존성 관리 및 Component Scan 기법을 학습하기 위해 작성된 프로젝트입니다.

---

## 📌 1. 프로젝트 개요 (Overview)

단일 모듈 프로젝트(Monolithic Architecture)에서는 모든 기능(REST API, WebSocket, 데이터베이스 공통 로직 등)이 하나의 프로젝트 내에 얽혀 있어 코드 재사용성이 떨어지고 결합도가 높아지는 문제가 있습니다.

본 프로젝트는 공통 로직을 담은 라이브러리 모듈(`common`)과 이를 참조하는 서로 다른 실행 애플리케이션 모듈(`rest`, `websocket`)로 분리하여 **멀티 모듈 아키텍처의 기본 원리와 구성 방식**을 보여줍니다.

---

## 🏛️ 2. 멀티 모듈(Multi-Module) 시스템의 이해 (Deep Dive)

### 2.1. 멀티 모듈 아키텍처란?
* **정의**: 하나의 저장소(Repository) 또는 Root 프로젝트 내에 독립적으로 구성된 여러 개의 모듈(Subproject)을 두고, 모듈 간의 의존 관계(Dependency)를 정의하여 하나의 거대한 시스템을 구축하는 소프트웨어 설계 방식입니다.
* **Monolith vs Multi-Module 비교**:
  * **단일 모듈 (Monolithic Module)**:
    * 프로젝트 내부 패키지(Controller, Service, Repository 등)로만 분리되어 있으며 빌드 시 단 하나의 JAR/WAR 파일이 생성됩니다.
    * 프로젝트 규모가 커질수록 패키지 간 경계가 흐려지고 무분별한 참조로 인해 복잡도(Spaghetti Code)가 증가합니다.
  * **멀티 모듈 (Multi-Module)**:
    * 물리적인 프로젝트(모듈) 수준에서 역할과 책임을 명확히 격리시킵니다.
    * 실행 및 배포 단위, 비즈니스 도메인, 공통 라이브러리 단위로 모듈을 분리하여 관리합니다.

### 2.2. 멀티 모듈 도입의 핵심 목적과 장점

```mermaid
graph TD
    subgraph Advantage ["멀티 모듈 도입의 이점"]
        A["1. 코드 재사용성 극대화<br/>(Reusability)"]
        B["2. 의존성 격리 및 경량화<br/>(Dependency Isolation)"]
        C["3. 단일 책임 & 독립 배포<br/>(SRP & Deployment)"]
        D["4. 빌드 성능 최적화<br/>(Incremental Build)"]
    end
```

1. **코드 재사용성 극대화 (Code Reusability)**
   * 회원(User), 결제(Payment) 등 핵심 도메인 모델이나 데이터베이스 접근 로직, 공통 유틸리티를 공통 모듈에 작성하면 `REST API`, `Admin Web`, `Batch Processor`, `Socket Server`에서 **중복 작성 없이 그대로 재사용**할 수 있습니다.
2. **의존성 격리 및 충돌 방지 (Dependency Isolation)**
   * 각 모듈별로 필요한 서드파티 라이브러리만 선별적으로 추가할 수 있습니다.
   * 예를 들어, `rest` 모듈에는 Spring WebMVC를, `websocket` 모듈에는 Spring WebSocket만 추가함으로써 불필요한 라이브러리가 섞여 들어가 크기가 비대해지거나 라이브러리 버전 충돌(Dependency Hell)이 발생하는 것을 방지합니다.
3. **독립적인 배포 및 단일 책임 원칙 (SRP)**
   * 각 애플리케이션 모듈(`rest`, `websocket`)은 개별적인 실행 가능한 JAR(`bootJar`)로 빌드되어 independent container/server로 배포할 수 있으며, 특정 서비스만 스케일 아웃(Scale-out)할 수 있습니다.
4. **증분 빌드(Incremental Build)를 통한 빌드 속도 향상**
   * Gradle은 변경이 없는 모듈의 빌드 결과물을 캐싱하므로, 특정 서브 모듈 수정 시 해당 모듈만 재빌드되어 전체 빌드/테스트 시간이 대폭 단축됩니다.

### 2.3. 멀티 모듈 설계 시 핵심 주의사항 (Best Practices & Anti-Patterns)
* ⚠️ **'공통 모듈(Common Module)의 늪' 방지 (Avoid Giant Common Module)**
  * 멀티 모듈 도입 시 흔히 범하는 실수 중 하나는 모든 공통 코드(유틸, 도메인, DTO, DB접근)를 하나의 `common` 모듈에 밀어 넣는 것입니다.
  * 이 경우 `common` 모듈이 거대해지고 결국 모든 모듈이 `common`에 강하게 결합되어 멀티 모듈의 장점을 잃게 됩니다.
  * **실무 권장 방식**: 공통 모듈도 `domain`, `core-service`, `common-util`, `external-client` 등으로 역할을 세분화하여 필요한 최소한의 의존성만 참조하도록 구성해야 합니다.
* ⚠️ **순환 의존성 (Circular Dependency) 금지**
  * 모듈 A가 모듈 B를 참조하고, 모듈 B가 다시 모듈 A를 참조하도록 설정하면 Gradle의 의존성 방향(DAG)이 깨져 빌드 오류가 발생합니다.
  * 항상 의존성 방향은 단방향(하향식)을 유지해야 합니다. (`rest` ➔ `common`, `websocket` ➔ `common`)

---

## 🏗️ 3. 현재 프로젝트 구조 및 멀티 모듈 구성 (Architecture)

### 모듈 구조도

```mermaid
graph TD
    subgraph Root ["multiMoudle (Root Project)"]
        REST [":rest (REST API Server)"]
        WS [":websocket (WebSocket Server)"]
        COMMON [":common (Shared Library Module)"]
    end

    REST -->|implementation project| COMMON
    WS -->|implementation project| COMMON
```

### 모듈별 역할 및 빌드 산출물 설정

| 모듈명 | 설명 및 역할 | `bootJar` | `jar` | 패키지 경로 |
| :--- | :--- | :---: | :---: | :--- |
| **`common`** | 공통 도메인, 유틸리티, 서비스 로직이 포함된 **라이브러리 모듈** | `false` | `true` | `org.example.common` |
| **`rest`** | REST API 요청을 처리하는 **독립 실행형 애플리케이션** | `true` | `false` | `org.example.rest` |
| **`websocket`** | WebSocket 통신을 처리하는 **독립 실행형 애플리케이션** | `true` | `false` | `org.example.websocket` |

---

## 🎓 4. 본 프로젝트를 통한 핵심 학습 내용 (Key Learning Points)

### 🔑 1) Gradle 빌드 옵션 제어 (`bootJar` vs `jar`)

독립 실행 가능한 Spring Boot 애플리케이션과, 다른 모듈의 라이브러리로 포함될 공통 모듈은 빌드 결과물 형태가 달라야 합니다.

* **공통 모듈 (`common/build.gradle`)**:
  ```groovy
  bootJar.enabled = false  // Executable Fat JAR 생성 안 함
  jar.enabled = true      // 클래스 파일들을 묶은 Plain JAR 생성
  ```
  `common` 모듈에는 `main()` 메서드가 들어있는 실행 가능한 JAR로 패키징할 필요가 없으므로 `bootJar`를 비활성화합니다.

* **실행 모듈 (`rest/build.gradle`, `websocket/build.gradle`)**:
  ```groovy
  bootJar.enabled = true   // java -jar 로 실행 가능한 Fat JAR 생성
  jar.enabled = false
  
  dependencies {
      implementation project(':common') // common 모듈 의존성 연결
  }
  ```

---

### 🔑 2) Spring Boot Cross-Module Component Scan 기법

#### 🚨 문제 발생원인
Spring Boot의 `@SpringBootApplication`은 기본적으로 **해당 어노테이션이 위치한 패키지와 그 하위 패키지**만 Component Scan 대상으로 탐색합니다.
* `RestApplication` 위치: `org.example.rest`
* `BeanTest` (공통 컴포넌트) 위치: `org.example.common`

두 클래스의 패키지 루트가 다르기 때문에, 기본 설정으로는 `RestApplication` 실행 시 `org.example.common.BeanTest`를 빈으로 찾지 못하여 `NoSuchBeanDefinitionException` 또는 주입 실패가 발생합니다.

#### 💡 해결 방법 (`scanBasePackages`)
실행 모듈의 메인 클래스에서 `@SpringBootApplication`의 `scanBasePackages` 옵션을 지정하여 타 모듈 패키지까지 스캔 범위를 확장합니다.

```java
package org.example.rest;

import org.example.common.BeanTest;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// org.example.rest 패키지뿐만 아니라 org.example.common 패키지도 스캔 대상에 명시
@SpringBootApplication(scanBasePackages = {"org.example.rest", "org.example.common"})
public class RestApplication {
    ...
}
```

---

### 🔑 3) 모듈 간 의존성 주입(DI) 및 동작 검증 패턴

공통 모듈(`common`)의 `@Component`인 `BeanTest`가 실행 모듈(`rest`, `websocket`)에 정상적으로 주입되었는지 검증하기 위해 생성자 주입 및 `@PostConstruct` 생명주기 콜백을 사용합니다.

* **`BeanTest.java` (in `common`)**:
  ```java
  package org.example.common;

  import org.springframework.stereotype.Component;

  @Component
  public class BeanTest {
      public void dependencyTest() {
          System.out.println("성공적으로 로딩됐습니다.");
      }
  }
  ```

* **`RestApplication.java` (in `rest`) / `WebsocketApplication.java` (in `websocket`)**:
  ```java
  @SpringBootApplication(scanBasePackages = {"org.example.rest", "org.example.common"})
  public class RestApplication {
      private final BeanTest beanTest;

      @Autowired
      public RestApplication(BeanTest beanTest) {
          this.beanTest = beanTest;
      }

      @PostConstruct
      public void dependencyTest() {
          beanTest.dependencyTest(); // 애플리케이션 시작 시 로딩 출력으로 검증
      }
      ...
  }
  ```

---

## 🚀 5. 빌드 및 실행 방법 (How to Run)

### 전제 조건
- Java 17 이상

### 빌드 (Build)
루트 모듈 경로(`multiMoudle`)에서 아래 명령어를 실행합니다.
```bash
./gradlew build
```

### 각 서브 모듈 실행 (Run Submodules)

1. **REST 애플리케이션 실행**:
   ```bash
   ./gradlew :rest:bootRun
   ```
   * 실행 시 콘솔에 `성공적으로 로딩됐습니다.` 문구가 출력되면 `common` 모듈의 빈이 정상 주입된 것입니다.

2. **WebSocket 애플리케이션 실행**:
   ```bash
   ./gradlew :websocket:bootRun
   ```

---

## 📚 6. 참고 자료 (References)
- [Spring Multi-Module 참조 블로그 1 (Velog)](https://velog.io/@jthugg/spring-multi-module)
- [Spring Multi-Module 참조 블로그 2 (Tistory)](https://devmg.tistory.com/343)