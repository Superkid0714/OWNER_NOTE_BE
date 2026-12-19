# 저장소 기여 가이드

## 프로젝트 개요

OwnerNote 백엔드는 Java 21, Spring Boot 4.1.2, Spring Web MVC를 사용하는 단일 모듈 프로젝트입니다.

## 빌드, 테스트 및 로컬 실행

JDK 21을 설치한 후 저장소 루트에서 프로젝트에 포함된 Gradle Wrapper로 다음 명령어를 실행합니다.

| 명령어 | 설명 |
| --- | --- |
| `./gradlew bootRun` | 로컬 웹 서버를 시작합니다. |
| `./gradlew test` | 전체 테스트를 실행합니다. |
| `./gradlew test --tests 'com.ownernote.OwnerNoteApplicationTests'` | 애플리케이션 기동 테스트만 실행합니다. |
| `./gradlew build` | 코드를 컴파일하고 검증과 테스트를 실행한 뒤 `build/libs/`에 애플리케이션 패키지를 생성합니다. |
