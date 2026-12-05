# 도서·출판사 코드 리뷰

2026년 12월 5일 · `lab_2-5` 브랜치의 작업 트리 기준

## 평가

**관심사 분리는 대체로 잘 되어 있고, 비즈니스 규칙의 캡슐화는 보완이 필요합니다.** 컨트롤러는 HTTP 요청과 응답을 처리하고, 서비스는 트랜잭션 안에서 필요한 저장소를 조합하며, DTO는 조회 결과를 응답으로 변환합니다. `PublisherService`가 두 저장소에서 출판사와 도서 수를 조회해 DTO에 넘기는 것은 이 책임 분리에 맞습니다. 먼저 해결할 문제는 등록 요청부터 엔티티 저장까지 출판사 연결이 보장되지 않는다는 점입니다. [PublisherController.java][publisher-controller] · [PublisherService.java][publisher-list] · [PublisherSimpleResponse.java][publisher-summary]

## 수정 순서

### 1. 도서 등록에서 출판사 연결을 보장한다

`BookCreateRequest`는 출판사를 필수로 받지만 `BookService.createBook()`은 요청의 출판사 객체를 사용하지 않습니다. 상세정보가 있으면 `BookDetail.publisher`에 출판사명 문자열을 넣습니다. 외래 키와 집계의 기준은 `Book.publisher.id`이므로, 이미 등록된 출판사의 이름을 요청에 넣어도 저장 시 `PUBLISHER_ID`가 `null`이어서 실패합니다. [BookCreateRequest.java][book-request] · [BookService.java][book-create] · [Book.java][book-publisher]

현재 서비스의 TODO는 기존 출판사의 존재 여부를 확인하는 흐름을 가리킵니다. 이 정책을 따른다면 요청에 `publisherId`를 받고, 서비스가 ISBN 중복과 출판사 존재 여부를 확인한 뒤 조회한 `Publisher`를 `Book` 생성에 전달하는 계약이 적절합니다. 기존 응답에서 `bookDetail.publisher`가 필요하면 연결된 `Publisher`의 이름으로 채울 수 있습니다. 과거 판본에 인쇄된 출판사명을 보존해야 한다면 해당 값에 별도 의미를 부여합니다. [BookService.java][book-create] · [BookDetail.java][book-detail-publisher] · [BookRepository.java][count-by-publisher]

### 2. 엔티티가 양방향 관계를 일관되게 관리하도록 한다

- `Book.builder().publisher(publisher).build()`는 `Book.publisher`만 채웁니다. 이후 같은 출판사로 `connectPublisher()`를 호출해도 조기 반환해서 `Publisher.books`가 채워지지 않습니다. `getBooks().clear()`로 반대쪽 목록만 변경할 수도 있습니다. [Book.java 생성자][book-constructor] · [Book.java 출판사 연결][connect-publisher] · [Publisher.java][publisher-collection]
- 현재 Lombok 설정에서 `new Publisher(...)`는 `books`가 `null`인 객체를 만듭니다. 이 객체에 `connectPublisher()`를 호출하면 `Book.publisher`가 먼저 바뀐 뒤 `Publisher.addBook()`에서 `NullPointerException`이 발생합니다. [Publisher.java][publisher-collection] · [Book.java][connect-publisher]
- `assignBookDetail()`로 같은 상세 객체를 두 책에 연결하면 두 `Book`이 같은 상세를 참조하고, `BookDetail`은 마지막 책을 가리킵니다. [Book.java 상세 연결][assign-detail] · [BookDetail.java 역방향 연결][link-book]

`Publisher.books`를 모든 생성 경로에서 초기화하고, `id`와 `books`를 외부에서 지정할 수 있는 전체 필드 생성자와 클래스 수준 빌더를 정리합니다. 컬렉션 getter는 읽기 전용 뷰를 제공하고, `Book`의 생성과 출판사 변경은 양쪽 참조를 함께 갱신하는 경로를 사용합니다. 상세정보를 한 번만 연결하는 정책이라면, 이미 다른 책에 연결된 상세 객체를 받아들이기 전에 거부합니다.

### 3. 출판사 삭제 정책과 JPA 매핑을 맞춘다

서비스 TODO에는 책이 있는 출판사의 삭제를 거부한다고 적혀 있습니다. 현재 `Publisher.books`의 `CascadeType.ALL`은 삭제를 책까지 전파합니다. H2에서 `publisherRepository.deleteById()`를 직접 호출했을 때 출판사와 연결 도서가 모두 삭제됐습니다. 출판사 삭제 API를 구현할 때는 이 관계의 삭제 전파를 제거하고, 서비스에서 연결 도서가 있으면 명시적으로 거부하며, DB 외래 키로 참조 무결성을 보장합니다. [Publisher.java][publisher-collection] · [PublisherService.java][publisher-delete-policy]

### 4. 출판사 목록과 상세의 집계 쿼리를 점검한다

목록은 출판사 목록 조회 1회와 출판사별 `COUNT` 쿼리로 구성됩니다. 상세는 도서 목록을 가져온 뒤 별도의 `COUNT`를 실행합니다. 별도 조회 사이에 도서 등록이나 삭제가 커밋되는 격리 수준에서는 `books`와 `bookCount`가 달라질 수 있습니다. 기존 집계 메서드 사용이 필수인 조건이 풀리면, 목록은 `GROUP BY`로 출판사별 도서 수를 한 번에 조회하고, 상세는 응답에 담는 전체 도서 목록에서 개수를 계산할 수 있습니다. [PublisherService.java][publisher-list] · [PublisherService.java 상세 조회][publisher-details] · [PublisherRepository.java][publisher-fetch]

## 검증 결과

- 임시 작업 트리 복사본의 H2에서 등록 실패, 삭제 전파, 생성 및 컬렉션 변경을 통한 출판사 연결 우회, 생성자에서 `books`가 `null`로 남는 문제, 상세정보 재연결 불일치를 재현했습니다. 다섯 재현 테스트는 현재 동작을 확인한다는 기준으로 통과했습니다.
- 기존 출판사 조회 테스트 2개도 통과했습니다. 목록과 상세의 0권·2권 응답과 존재하지 않는 출판사의 404를 확인했습니다. [PublisherControllerTest.java][publisher-test]
- 전체 테스트 실행에서는 기존 `BookRepositoryTest` 7개가 `PUBLISHER_ID`가 없는 도서를 저장해 오류가 났습니다. 등록을 수정할 때 테스트 데이터도 출판사가 연결된 도서를 준비해야 합니다. [BookRepositoryTest.java][book-repository-test]

첫 수정의 완료 기준은 기존 출판사로 도서가 등록되고, 존재하지 않는 출판사는 의도한 오류로 거부되며, 등록 후 출판사 상세의 `books`와 `bookCount`에 새 도서가 반영되는 것입니다.

[publisher-controller]: ../src/main/java/com/inspirecamp7/myspringboot4lab/book/controller/PublisherController.java#L24
[publisher-list]: ../src/main/java/com/inspirecamp7/myspringboot4lab/book/service/PublisherService.java#L25
[publisher-summary]: ../src/main/java/com/inspirecamp7/myspringboot4lab/book/dto/response/PublisherSimpleResponse.java#L16
[book-request]: ../src/main/java/com/inspirecamp7/myspringboot4lab/book/dto/request/BookCreateRequest.java#L34
[book-create]: ../src/main/java/com/inspirecamp7/myspringboot4lab/book/service/BookService.java#L34
[book-publisher]: ../src/main/java/com/inspirecamp7/myspringboot4lab/book/entity/Book.java#L52
[book-detail-publisher]: ../src/main/java/com/inspirecamp7/myspringboot4lab/book/entity/BookDetail.java#L42
[count-by-publisher]: ../src/main/java/com/inspirecamp7/myspringboot4lab/book/repository/BookRepository.java#L52
[book-constructor]: ../src/main/java/com/inspirecamp7/myspringboot4lab/book/entity/Book.java#L56
[connect-publisher]: ../src/main/java/com/inspirecamp7/myspringboot4lab/book/entity/Book.java#L89
[publisher-collection]: ../src/main/java/com/inspirecamp7/myspringboot4lab/book/entity/Publisher.java#L42
[assign-detail]: ../src/main/java/com/inspirecamp7/myspringboot4lab/book/entity/Book.java#L84
[link-book]: ../src/main/java/com/inspirecamp7/myspringboot4lab/book/entity/BookDetail.java#L60
[publisher-delete-policy]: ../src/main/java/com/inspirecamp7/myspringboot4lab/book/service/PublisherService.java#L46
[publisher-details]: ../src/main/java/com/inspirecamp7/myspringboot4lab/book/service/PublisherService.java#L34
[publisher-fetch]: ../src/main/java/com/inspirecamp7/myspringboot4lab/book/repository/PublisherRepository.java#L18
[publisher-test]: ../src/test/java/com/inspirecamp7/myspringboot4lab/book/controller/PublisherControllerTest.java#L34
[book-repository-test]: ../src/test/java/com/inspirecamp7/myspringboot4lab/book/repository/BookRepositoryTest.java#L34
