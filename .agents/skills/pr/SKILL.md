---
name: pr
description: “PR”, “PR 해줘” 같은 GitHub PR 생성 명령과 초안 작성, 기존 PR 수정 요청에 사용한다.
---

# PR 워크플로우

1. 사용자가 지정한 조건을 파악한다.
2. 사용자 요청과 조건을 [pr-creator](../../roles/pr-creator.md) 서브 에이전트에 전달해 작업을 위임한다.
3. 반환된 결과를 확인하고 PR 작성자의 출력 프로토콜에 따라 보고한다.
