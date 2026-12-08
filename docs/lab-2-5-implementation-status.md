# 실습 2-5 미구현 항목 점검

2026년 12월 8일 · `lab_2-5` 브랜치 · 기준 커밋 `a633caf`

실습 체크리스트의 요구사항을 현재 소스와 테스트 코드에 대조했습니다. 테스트는 실행하지 않았습니다.

## 구현이 남은 항목

### 출판사 수정과 삭제

`PublisherService`의 수정·삭제 기능은 주석으로 남아 있습니다. `PUT /api/publishers/{id}`와 `DELETE /api/publishers/{id}`도 등록되어 있지 않습니다. [PublisherService.java][publisher-service] · [PublisherController.java][publisher-controller]

| 기능 | 남은 동작 | 작성된 테스트 |
| --- | --- | --- |
| 출판사 수정 | 사용하지 않는 이름으로 변경하거나 현재 이름을 유지하면 성공한다. 다른 출판사의 이름으로 변경하면 409, 대상 출판사가 없으면 404를 반환한다. | [PublisherControllerTest.Update][publisher-update-test] |
| 출판사 삭제 | 소속 도서가 없으면 삭제 후 빈 본문의 204를 반환한다. 소속 도서가 있으면 409를 반환하고 출판사와 도서를 보존한다. 대상 출판사가 없으면 404를 반환한다. | [PublisherControllerTest.Delete][publisher-delete-test] |

`PublisherServiceTest`에서 서비스를 직접 호출하는 수정 4개와 삭제 3개 케이스가 남아 있습니다. [PublisherServiceTest.java][publisher-service-test]

### 출판사 ID로 도서의 출판사 변경

실습 테스트는 `PUT /api/books/{id}`에 `publisherId`를 보내 양쪽 출판사의 도서 목록과 개수가 바뀌는지 확인합니다. 존재하지 않는 ID를 보내면 404와 `PUBLISHER_NOT_FOUND_BY_ID`를 기대합니다. 현재 기본 정보 수정 DTO에는 `publisherId`가 없으며 상세정보 수정 API는 `publisher`에 받은 **이름**으로 출판사를 찾아 연결합니다. 존재하지 않는 이름은 `PUBLISHER_NOT_FOUND_BY_NAME`으로 처리합니다. [BookUpdateRequest.java][book-update-request] · [BookService.java][book-detail-service] · [출판사 변경 테스트][book-publisher-change-test] · [없는 출판사 ID 테스트][book-publisher-missing-test]

### ISBN 형식 검증

등록 요청의 ISBN에는 `@NotBlank`만 적용되어 있습니다. 실습 테스트는 `invalid-isbn`에 대해 400을 기대하고, 유효한 10자리 및 13자리 ISBN의 등록을 확인합니다. [BookCreateRequest.java][isbn-validation] · [BookControllerTest의 ISBN 입력값][isbn-validation-test]

## 구현된 도서 수정 기능의 테스트 공백

| 기능 | 현재 구현 | 테스트 상태 |
| --- | --- | --- |
| ISBN을 포함한 기본 정보 수정 | `PATCH /api/books/{id}`에서 기존 ISBN을 명시해도 수정을 허용하고, 다른 도서가 사용 중인 ISBN이면 409를 반환한다. | 서비스 테스트는 ISBN을 생략했을 때 기존 값이 유지되는 경우를 확인한다. 기존 ISBN을 명시하는 경우와 중복 ISBN 예외는 실습의 `PUT` 테스트에 작성되어 있다. [서비스 구현][book-update-service] · [서비스 테스트][book-update-service-test] · [API 테스트][book-isbn-update-test] |
| 상세정보 수정 | `PATCH /api/books/{id}/detail`에서 기존 상세정보를 갱신하고, 상세정보가 없으면 생성한다. | `updateBookDetail()`을 직접 호출하는 서비스 테스트와 이 `PATCH` 경로를 요청하는 API 테스트는 아직 작성되지 않았다. 기존 `PUT` 테스트는 기본 정보와 상세정보 수정을 한 번에 요청한다. [서비스 구현][book-detail-service] · [API 구현][book-detail-controller] · [API 테스트][book-detail-update-test] |
| 출판사 이름으로 변경 | 상세정보 수정 요청의 `publisher` 이름으로 도서의 출판사 연결과 상세정보의 출판사명 필드를 갱신한다. | 이름으로 변경하는 성공 케이스와 존재하지 않는 이름의 거부 케이스는 현재 수정 경로에서 직접 검증되지 않는다. 기존 테스트는 `publisherId`를 보낸다. [서비스 구현][book-detail-service] · [API 테스트][book-publisher-change-test] |

## 실습 API 테스트와 현재 구현의 차이

| 항목 | 실습 테스트가 기대하는 계약 | 현재 코드 |
| --- | --- | --- |
| 출판사 등록 | `POST /api/publishers` → 201 | `ResponseEntity.ok()`로 200을 반환한다. [구현][publisher-controller] · [테스트][publisher-create-test] |
| 도서 수정 | `PUT /api/books/{id}`에서 기본 정보와 상세정보를 함께 수정한다. | 기본 정보는 `PATCH /api/books/{id}`, 상세정보는 `PATCH /api/books/{id}/detail`로 처리한다. [구현][book-update-controller] · [테스트][book-detail-update-test] |
| 도서 삭제 | `DELETE /api/books/{id}` → 빈 본문의 204 | 삭제를 수행한 뒤 200과 `ApiResponse` 본문을 반환한다. [구현][book-delete-controller] · [테스트][book-delete-test] |
| ISBN 조회와 저자·제목 검색 | `/api/books/isbn/{isbn}`, `/api/books/search/author?author=Joshua`, `/api/books/search/title?title=Complete` | 컨트롤러의 세 경로는 끝에 `/`가 있고, 제목 검색의 요청 파라미터는 `author`로 선언되어 있다. [ISBN 조회 구현][book-isbn-controller] · [검색 구현][book-search-controller] · [검색 테스트][book-search-test] |

제목 부분 검색은 서비스에서 `findByTitleContainingIgnoreCase()`를 호출하며, 저장소와 서비스 테스트가 작성되어 있습니다. [BookService.java][book-title-service] · [BookRepositoryTest.java][book-title-repository-test] · [BookServiceTest.java][book-title-service-test]

[publisher-service]: ../src/main/java/com/inspirecamp7/myspringboot4lab/book/service/PublisherService.java#L82
[publisher-controller]: ../src/main/java/com/inspirecamp7/myspringboot4lab/book/controller/PublisherController.java#L60
[publisher-service-test]: ../src/test/java/com/inspirecamp7/myspringboot4lab/book/service/PublisherServiceTest.java#L34
[publisher-update-test]: ../src/test/java/com/inspirecamp7/myspringboot4lab/book/controller/PublisherControllerTest.java#L231
[publisher-delete-test]: ../src/test/java/com/inspirecamp7/myspringboot4lab/book/controller/PublisherControllerTest.java#L319
[publisher-create-test]: ../src/test/java/com/inspirecamp7/myspringboot4lab/book/controller/PublisherControllerTest.java#L54
[book-update-request]: ../src/main/java/com/inspirecamp7/myspringboot4lab/book/dto/request/BookUpdateRequest.java#L10
[isbn-validation]: ../src/main/java/com/inspirecamp7/myspringboot4lab/book/dto/request/BookCreateRequest.java#L23
[isbn-validation-test]: ../src/test/java/com/inspirecamp7/myspringboot4lab/book/controller/BookControllerTest.java#L244
[book-update-service]: ../src/main/java/com/inspirecamp7/myspringboot4lab/book/service/BookService.java#L118
[book-detail-service]: ../src/main/java/com/inspirecamp7/myspringboot4lab/book/service/BookService.java#L154
[book-update-service-test]: ../src/test/java/com/inspirecamp7/myspringboot4lab/book/service/BookServiceTest.java#L285
[book-title-service]: ../src/main/java/com/inspirecamp7/myspringboot4lab/book/service/BookService.java#L146
[book-title-repository-test]: ../src/test/java/com/inspirecamp7/myspringboot4lab/book/repository/BookRepositoryTest.java#L114
[book-title-service-test]: ../src/test/java/com/inspirecamp7/myspringboot4lab/book/service/BookServiceTest.java#L183
[book-isbn-controller]: ../src/main/java/com/inspirecamp7/myspringboot4lab/book/controller/BookController.java#L56
[book-update-controller]: ../src/main/java/com/inspirecamp7/myspringboot4lab/book/controller/BookController.java#L70
[book-detail-controller]: ../src/main/java/com/inspirecamp7/myspringboot4lab/book/controller/BookController.java#L80
[book-delete-controller]: ../src/main/java/com/inspirecamp7/myspringboot4lab/book/controller/BookController.java#L89
[book-search-controller]: ../src/main/java/com/inspirecamp7/myspringboot4lab/book/controller/BookController.java#L99
[book-search-test]: ../src/test/java/com/inspirecamp7/myspringboot4lab/book/controller/BookControllerTest.java#L295
[book-detail-update-test]: ../src/test/java/com/inspirecamp7/myspringboot4lab/book/controller/BookControllerTest.java#L403
[book-publisher-change-test]: ../src/test/java/com/inspirecamp7/myspringboot4lab/book/controller/BookControllerTest.java#L439
[book-isbn-update-test]: ../src/test/java/com/inspirecamp7/myspringboot4lab/book/controller/BookControllerTest.java#L468
[book-publisher-missing-test]: ../src/test/java/com/inspirecamp7/myspringboot4lab/book/controller/BookControllerTest.java#L513
[book-delete-test]: ../src/test/java/com/inspirecamp7/myspringboot4lab/book/controller/BookControllerTest.java#L539
