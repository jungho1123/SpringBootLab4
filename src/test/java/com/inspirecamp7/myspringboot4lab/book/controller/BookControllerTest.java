package com.inspirecamp7.myspringboot4lab.book.controller;

import static com.inspirecamp7.myspringboot4lab.book.BookTestFixtures.*;
import static org.assertj.core.api.Assertions.*;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.MethodArgumentNotValidException;

import com.inspirecamp7.myspringboot4lab.book.entity.Book;
import com.inspirecamp7.myspringboot4lab.book.entity.BookDetail;
import com.inspirecamp7.myspringboot4lab.book.entity.Publisher;
import com.inspirecamp7.myspringboot4lab.book.repository.BookDetailRepository;
import com.inspirecamp7.myspringboot4lab.book.repository.BookRepository;
import com.inspirecamp7.myspringboot4lab.book.repository.PublisherRepository;

import jakarta.persistence.EntityManager;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.JsonNodeFactory;
import tools.jackson.databind.node.ObjectNode;

@SpringBootTest(properties = {
	"spring.datasource.url=jdbc:h2:mem:book_api_test",
	"spring.boot.admin.client.enabled=false"
})
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
@DisplayName("도서 API")
class BookControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private EntityManager entityManager;

	@Autowired
	private BookRepository bookRepository;

	@Autowired
	private BookDetailRepository bookDetailRepository;

	@Autowired
	private PublisherRepository publisherRepository;

	private Long publisherId;

	@BeforeEach
	void setUp() {
		Publisher publisher = publisher("출판사 A");
		entityManager.persist(publisher);
		publisherId = publisher.getId();
	}

	private Book persistBook(Long publisherId, String title, String author, String isbn, BookDetail detail) {
		Book book = book(entityManager.find(Publisher.class, publisherId), title, author, isbn);
		if (detail != null) {
			book.assignBookDetail(detail);
		}
		entityManager.persist(book);
		entityManager.flush();
		entityManager.clear();
		return book;
	}

	private ObjectNode bookJson(Long publisherId) {
		return JsonNodeFactory.instance.objectNode()
			.put("title", "새 도서")
			.put("author", "새 저자")
			.put("isbn", "9780132350884")
			.put("price", 10000)
			.put("publishDate", "2020-01-01")
			.put("publisherId", publisherId);
	}

	private ResultActions createBook(ObjectNode body) throws Exception {
		return mockMvc.perform(post("/api/books").contentType(MediaType.APPLICATION_JSON).content(body.toString()));
	}

	@Nested
	@DisplayName("도서 등록 API와 요청 유효성 검증")
	class Create {

		static Stream<Arguments> invalidBookFields() {
			JsonNodeFactory json = JsonNodeFactory.instance;
			return Stream.of(
				Arguments.of("title", json.stringNode("")),
				Arguments.of("author", json.stringNode("")),
				Arguments.of("isbn", json.stringNode("invalid-isbn")),
				Arguments.of("price", json.numberNode(-100)),
				Arguments.of("price", json.numberNode(-1)),
				Arguments.of("publishDate", json.stringNode(LocalDate.now().plusDays(1).toString())),
				Arguments.of("publisherId", json.nullNode())
			);
		}

		static Stream<Arguments> validBookBoundaryValues() {
			JsonNodeFactory json = JsonNodeFactory.instance;
			LocalDate today = LocalDate.now();
			return Stream.of(
				Arguments.of("price", json.numberNode(0)),
				Arguments.of("price", json.numberNode(1)),
				Arguments.of("publishDate", json.stringNode(today.minusDays(1).toString())),
				Arguments.of("publishDate", json.stringNode(today.toString())),
				Arguments.of("isbn", json.stringNode("0134685997")),
				Arguments.of("isbn", json.stringNode("9780134685991"))
			);
		}

		@Test
		@DisplayName("상세정보를 포함해 도서를 등록하면 201을 반환하고 지정한 출판사와 상세정보가 DB에 연결된다")
		void createsBookWithPublisherAndDetail() throws Exception {
			// given
			ObjectNode body = bookJson(publisherId);
			body.putObject("bookDetail")
				.put("description", "실습 도서 소개")
				.put("language", "한국어")
				.put("pageCount", 320)
				.put("edition", "1판");

			// when
			ResultActions response = createBook(body);

			// then
			response.andExpect(status().isCreated())
				.andExpect(jsonPath("$.data.id").isNumber())
				.andExpect(jsonPath("$.data.publisher.id").value(publisherId))
				.andExpect(jsonPath("$.data.publisher.name").value("출판사 A"))
				.andExpect(jsonPath("$.data.bookDetail.id").isNumber())
				.andExpect(jsonPath("$.data.bookDetail.description").value("실습 도서 소개"))
				.andExpect(jsonPath("$.data.bookDetail.pageCount").value(320));
			entityManager.flush();
			entityManager.clear();
			Book saved = bookRepository.findByIsbn(body.get("isbn").asString()).orElseThrow();
			assertThat(saved.getPublisher().getId()).isEqualTo(publisherId);
			assertThat(bookDetailRepository.findByBookId(saved.getId())).isPresent();
		}

		@Test
		@DisplayName("상세정보 없이 도서를 등록하면 201 응답에 출판사 ID와 null 상세정보가 포함된다")
		void createsBookWithoutDetail() throws Exception {
			// given
			ObjectNode body = bookJson(publisherId);

			// when
			ResultActions response = createBook(body);

			// then
			response.andExpect(status().isCreated())
				.andExpect(jsonPath("$.data.publisher.id").value(publisherId))
				.andExpect(jsonPath("$.data.bookDetail").value(nullValue()));
		}

		@Test
		@DisplayName("등록된 ISBN으로 도서 등록을 요청하면 409와 중복 메시지를 반환하고 도서는 추가되지 않는다")
		void rejectsCreationWithDuplicateIsbn() throws Exception {
			// given
			ObjectNode body = bookJson(publisherId);
			Book existing = persistBook(publisherId, "기존 도서", "기존 저자", body.get("isbn").asString(), null);

			// when
			ResultActions response = createBook(body);

			// then
			response.andExpect(status().isConflict())
				.andExpect(jsonPath("$.success").value(false))
				.andExpect(jsonPath("$.code").value("ERROR_ALREADY_EXISTS_ISBN"))
				.andExpect(jsonPath("$.message").value("이미 존재하는 ISBN 입니다."));
			assertThat(bookRepository.findAll()).extracting(Book::getId).containsExactly(existing.getId());
		}

		@Test
		@DisplayName("존재하지 않는 출판사로 도서 등록을 요청하면 404와 오류 메시지를 반환하고 도서는 저장되지 않는다")
		void rejectsCreationWithMissingPublisher() throws Exception {
			// given
			ObjectNode body = bookJson(Long.MAX_VALUE);

			// when
			ResultActions response = createBook(body);

			// then
			response.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.success").value(false))
				.andExpect(jsonPath("$.code").value("PUBLISHER_NOT_FOUND_BY_ID"))
				.andExpect(jsonPath("$.message").value("해당 ID에 맞는 출판사를 찾지 못했습니다."));
			assertThat(bookRepository.count()).isZero();
		}

		@Test
		@DisplayName("여러 필드가 유효하지 않은 도서 등록 요청은 400과 유효성 오류를 반환하고 도서는 저장되지 않는다")
		void rejectsCreationWhenSeveralFieldsAreInvalid() throws Exception {
			// given
			ObjectNode body = bookJson(publisherId).put("title", "").put("author", "").put("isbn", "invalid-isbn")
				.put("price", -100)
				.put("publishDate", LocalDate.now().plusDays(1).toString())
				.putNull("publisherId");

			// when
			ResultActions response = createBook(body);

			// then
			response.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.success").value(false))
				.andExpect(jsonPath("$.code").value("INVALID_INPUT"))
				.andExpect(jsonPath("$.message").isNotEmpty());
			assertThat(bookRepository.count()).isZero();
		}

		@ParameterizedTest(name = "{displayName} [{0} = {1}]")
		@MethodSource("invalidBookFields")
		@DisplayName("도서 등록 요청의 필드 하나가 유효하지 않으면 400을 반환하고 해당 필드만 오류로 식별한다")
		void rejectsOneInvalidBookField(String field, JsonNode value) throws Exception {
			// given
			ObjectNode body = bookJson(publisherId);
			body.set(field, value);

			// when
			ResultActions response = createBook(body);

			// then
			response.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("INVALID_INPUT"))
				.andExpect(result -> assertThat(result.getResolvedException())
					.isInstanceOfSatisfying(MethodArgumentNotValidException.class, error ->
						assertThat(error.getBindingResult().getFieldErrors()).singleElement()
							.satisfies(fieldError -> assertThat(fieldError.getField()).isEqualTo(field))));
			assertThat(bookRepository.count()).isZero();
		}

		@ParameterizedTest(name = "{displayName} [{0} = {1}]")
		@MethodSource("validBookBoundaryValues")
		@DisplayName("가격, 발행일, ISBN의 유효한 경계값으로 등록하면 도서가 저장되고 201 응답에 입력값이 포함된다")
		void acceptsValidBookBoundaryValue(String field, JsonNode value) throws Exception {
			// given
			ObjectNode body = bookJson(publisherId);
			body.set(field, value);

			// when
			ResultActions response = createBook(body);

			// then
			response.andExpect(status().isCreated())
				.andExpect(jsonPath("$.data." + field).value(value.isNumber() ? value.intValue() : value.asString()))
				.andExpect(jsonPath("$.data.publisher.id").value(publisherId));
			assertThat(bookRepository.existsByIsbn(body.get("isbn").asString())).isTrue();
		}

		@Test
		@DisplayName("한 출판사에 도서 세 권을 등록하면 출판사 조회에서 도서 수 3과 세 권의 ISBN을 반환한다")
		void registersThreeBooksUnderOnePublisher() throws Exception {
			// given
			List<String> isbns = List.of("9780134685991", "9780321336781", "9780735619678");

			// when
			List<ResultActions> registrations = new ArrayList<>();
			for (String isbn : isbns) {
				registrations.add(createBook(bookJson(publisherId).put("isbn", isbn)));
			}
			entityManager.flush();
			entityManager.clear();
			ResultActions response = mockMvc.perform(get("/api/publishers/{id}", publisherId));

			// then
			for (ResultActions registration : registrations) {
				registration.andExpect(status().isCreated())
					.andExpect(jsonPath("$.data.publisher.id").value(publisherId));
			}
			response.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.bookCount").value(3))
				.andExpect(jsonPath("$.data.books[*].isbn").value(containsInAnyOrder(isbns.toArray(String[]::new))));
		}
	}

	@Nested
	@DisplayName("도서 목록 조회 및 검색 API")
	class GetAll {

		@Test
		@DisplayName("전체 도서를 조회하면 200 응답에 도서 목록, 출판사별 도서 수, 상세정보가 포함된다")
		void listsBooksWithPublisherAndDetail() throws Exception {
			// given
			BookDetail detail = detail();
			Book first = persistBook(publisherId, "Effective Java", "Joshua Bloch", "9780134685991", detail);
			Book second = persistBook(publisherId, "Java Puzzlers", "Joshua Bloch", "9780321336781", null);

			// when
			ResultActions response = mockMvc.perform(get("/api/books"));

			// then
			String detailedBook = "$.data[?(@.id == " + first.getId() + ")]";
			response.andExpect(status().isOk())
				.andExpect(jsonPath("$.data[*].isbn").value(containsInAnyOrder(first.getIsbn(), second.getIsbn())))
				.andExpect(jsonPath(detailedBook + ".publisher.name").value(contains("출판사 A")))
				.andExpect(jsonPath(detailedBook + ".publisher.bookCount").value(contains(2)))
				.andExpect(jsonPath(detailedBook + ".bookDetail.description").value(contains(detail.getDescription())));
		}

		@Test
		@DisplayName("저자명 일부로 검색하면 200 응답에 해당 문자열을 포함하는 저자의 도서만 반환한다")
		void searchesOnlyMatchingBooksByAuthor() throws Exception {
			// given
			Book first = persistBook(publisherId, "Effective Java", "Joshua Bloch", "9780134685991", null);
			Book second = persistBook(publisherId, "Java Puzzlers", "Joshua Bloch", "9780321336781", null);
			persistBook(publisherId, "Code Complete", "Steve McConnell", "9780735619678", null);

			// when
			ResultActions response = mockMvc.perform(get("/api/books/search/author/").param("author", "Joshua"));

			// then
			response.andExpect(status().isOk())
				.andExpect(jsonPath("$.data[*].isbn").value(containsInAnyOrder(first.getIsbn(), second.getIsbn())));
		}

		@Test
		@DisplayName("제목 일부로 검색하면 200 응답에 해당 문자열을 포함하는 제목의 도서만 반환한다")
		void searchesOnlyMatchingBooksByTitle() throws Exception {
			// given
			Book book = persistBook(publisherId, "Code Complete", "Steve McConnell", "9780735619678", null);
			persistBook(publisherId, "Effective Java", "Joshua Bloch", "9780134685991", null);

			// when
			ResultActions response = mockMvc.perform(get("/api/books/search/title/").param("title", "Complete"));

			// then
			response.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.length()").value(1))
				.andExpect(jsonPath("$.data[0].isbn").value(book.getIsbn()))
				.andExpect(jsonPath("$.data[0].title").value(book.getTitle()));
		}
	}

	@Nested
	@DisplayName("ID 또는 ISBN으로 도서 단건 조회 API")
	class GetOne {

		@Test
		@DisplayName("도서를 ID로 조회하면 200 응답에 요청한 도서와 연결된 출판사 및 상세정보 ID가 포함된다")
		void getsBookByIdWithPublisherAndDetail() throws Exception {
			// given
			BookDetail detail = detail();
			Book book = persistBook(publisherId, "Effective Java", "Joshua Bloch", "9780134685991", detail);

			// when
			ResultActions response = mockMvc.perform(get("/api/books/{id}", book.getId()));

			// then
			response.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.id").value(book.getId()))
				.andExpect(jsonPath("$.data.title").value(book.getTitle()))
				.andExpect(jsonPath("$.data.publisher.id").value(publisherId))
				.andExpect(jsonPath("$.data.bookDetail.id").value(detail.getId()));
		}

		@Test
		@DisplayName("도서를 ISBN으로 조회하면 200 응답에 요청한 ISBN과 해당 도서 ID가 포함된다")
		void getsBookByIsbn() throws Exception {
			// given
			Book book = persistBook(publisherId, "Effective Java", "Joshua Bloch", "9780134685991", detail());

			// when
			ResultActions response = mockMvc.perform(get("/api/books/isbn/{isbn}", book.getIsbn()));

			// then
			response.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.id").value(book.getId()))
				.andExpect(jsonPath("$.data.isbn").value(book.getIsbn()));
		}

		@Test
		@DisplayName("존재하지 않는 도서 ID로 조회하면 404와 도서 미존재 코드 및 메시지를 반환한다")
		void returnsNotFoundForMissingBook() throws Exception {
			// given
			Long missingId = Long.MAX_VALUE;

			// when
			ResultActions response = mockMvc.perform(get("/api/books/{id}", missingId));

			// then
			response.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.success").value(false))
				.andExpect(jsonPath("$.code").value("BOOK_NOT_FOUND_BY_ID"))
				.andExpect(jsonPath("$.message").value("해당 ID에 맞는 도서를 찾지 못했습니다."));
		}

		@Test
		@DisplayName("상세정보가 없는 도서를 조회하면 200 응답에 출판사 ID와 null 상세정보가 포함된다")
		void getsBookWithPublisherAndNullDetail() throws Exception {
			// given
			Book book = persistBook(publisherId, "Effective Java", "Joshua Bloch", "9780134685991", null);

			// when
			ResultActions response = mockMvc.perform(get("/api/books/{id}", book.getId()));

			// then
			response.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.id").value(book.getId()))
				.andExpect(jsonPath("$.data.publisher.id").value(publisherId))
				.andExpect(jsonPath("$.data.bookDetail").value(nullValue()));
		}
	}

	@Nested
	@DisplayName("도서 기본 정보, 상세정보 및 출판사 변경 API")
	class Update {

		@Test
		@DisplayName("도서를 수정하면 200 응답에 바뀐 기본 정보와 상세정보가 포함되고 수정한 상세 설명이 저장된다")
		void updatesBasicFieldsAndDetail() throws Exception {
			// given
			Book book = persistBook(publisherId, "기존 제목", "기존 저자", "9780134685991", detail());
			ObjectNode body = bookJson(publisherId).put("isbn", book.getIsbn())
				.put("title", "개정판 제목")
				.put("author", "수정 저자")
				.put("price", 15000)
				.put("publishDate", "2021-02-03");
			body.putObject("bookDetail")
				.put("description", "개정판 소개")
				.put("language", "한국어")
				.put("pageCount", 350)
				.put("edition", "2판");

			// when
			ResultActions response = mockMvc.perform(put("/api/books/{id}", book.getId())
				.contentType(MediaType.APPLICATION_JSON).content(body.toString()));

			// then
			response.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.id").value(book.getId()))
				.andExpect(jsonPath("$.data.title").value("개정판 제목"))
				.andExpect(jsonPath("$.data.author").value("수정 저자"))
				.andExpect(jsonPath("$.data.isbn").value(book.getIsbn()))
				.andExpect(jsonPath("$.data.price").value(15000))
				.andExpect(jsonPath("$.data.publishDate").value("2021-02-03"))
				.andExpect(jsonPath("$.data.bookDetail.description").value("개정판 소개"))
				.andExpect(jsonPath("$.data.bookDetail.pageCount").value(350));
			entityManager.flush();
			entityManager.clear();
			assertThat(bookDetailRepository.findByBookId(book.getId())).hasValueSatisfying(saved ->
				assertThat(saved.getDescription()).isEqualTo("개정판 소개"));
		}

		@Test
		@DisplayName("도서의 출판사를 변경하면 200을 반환하고 기존 출판사와 새 출판사의 도서 목록 및 개수가 갱신된다")
		void movesBookAndUpdatesBothPublishersBookListsAndCounts() throws Exception {
			// given
			Publisher other = publisher("출판사 B");
			entityManager.persist(other);
			Book remaining = persistBook(publisherId, "Effective Java", "Joshua Bloch", "9780134685991", null);
			Book moved = persistBook(publisherId, "Java Puzzlers", "Joshua Bloch", "9780321336781", null);
			Book existing = persistBook(other.getId(), "Code Complete", "Steve McConnell", "9780735619678", null);
			ObjectNode body = bookJson(other.getId()).put("isbn", moved.getIsbn())
				.put("title", moved.getTitle()).put("author", moved.getAuthor());

			// when
			ResultActions response = mockMvc.perform(put("/api/books/{id}", moved.getId())
				.contentType(MediaType.APPLICATION_JSON).content(body.toString()));

			// then
			response.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.publisher.id").value(other.getId()));
			entityManager.flush();
			entityManager.clear();
			assertThat(bookRepository.countByPublisherId(publisherId)).isEqualTo(1L);
			assertThat(bookRepository.countByPublisherId(other.getId())).isEqualTo(2L);
			assertThat(publisherRepository.findByIdWithBooks(publisherId).orElseThrow().getBooks())
				.extracting(Book::getId).containsExactly(remaining.getId());
			assertThat(publisherRepository.findByIdWithBooks(other.getId()).orElseThrow().getBooks())
				.extracting(Book::getId).containsExactlyInAnyOrder(existing.getId(), moved.getId());
		}

		@Test
		@DisplayName("기존 ISBN을 유지하고 제목을 수정하면 200을 반환하며 새 제목과 기존 ISBN이 DB에 저장된다")
		void updatesBookWhileKeepingItsOwnIsbn() throws Exception {
			// given
			Book book = persistBook(publisherId, "Effective Java", "Joshua Bloch", "9780134685991", null);
			ObjectNode body = bookJson(publisherId).put("isbn", book.getIsbn()).put("title", "개정판 제목");

			// when
			ResultActions response = mockMvc.perform(put("/api/books/{id}", book.getId())
				.contentType(MediaType.APPLICATION_JSON).content(body.toString()));

			// then
			response.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.id").value(book.getId()))
				.andExpect(jsonPath("$.data.title").value("개정판 제목"))
				.andExpect(jsonPath("$.data.isbn").value(book.getIsbn()));
			entityManager.flush();
			entityManager.clear();
			Book saved = bookRepository.findById(book.getId()).orElseThrow();
			assertThat(saved.getIsbn()).isEqualTo(book.getIsbn());
			assertThat(saved.getTitle()).isEqualTo("개정판 제목");
		}

		@Test
		@DisplayName("다른 도서의 ISBN으로 변경을 요청하면 409를 반환하고 기존 ISBN과 제목이 유지된다")
		void rejectsUpdatingToAnotherBooksIsbn() throws Exception {
			// given
			Book book = persistBook(publisherId, "Effective Java", "Joshua Bloch", "9780134685991", null);
			Book other = persistBook(publisherId, "Java Puzzlers", "Joshua Bloch", "9780321336781", null);
			ObjectNode body = bookJson(publisherId).put("isbn", other.getIsbn());

			// when
			ResultActions response = mockMvc.perform(put("/api/books/{id}", book.getId())
				.contentType(MediaType.APPLICATION_JSON).content(body.toString()));

			// then
			response.andExpect(status().isConflict())
				.andExpect(jsonPath("$.code").value("ERROR_ALREADY_EXISTS_ISBN"));
			entityManager.flush();
			entityManager.clear();
			Book saved = bookRepository.findById(book.getId()).orElseThrow();
			assertThat(saved.getIsbn()).isEqualTo(book.getIsbn());
			assertThat(saved.getTitle()).isEqualTo(book.getTitle());
		}

		@Test
		@DisplayName("존재하지 않는 출판사로 변경을 요청하면 404를 반환하고 기존 출판사와 제목이 유지된다")
		void rejectsMovingBookToMissingPublisher() throws Exception {
			// given
			Book book = persistBook(publisherId, "Effective Java", "Joshua Bloch", "9780134685991", null);
			ObjectNode body = bookJson(Long.MAX_VALUE).put("isbn", book.getIsbn());

			// when
			ResultActions response = mockMvc.perform(put("/api/books/{id}", book.getId())
				.contentType(MediaType.APPLICATION_JSON).content(body.toString()));

			// then
			response.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("PUBLISHER_NOT_FOUND_BY_ID"));
			entityManager.flush();
			entityManager.clear();
			Book saved = bookRepository.findById(book.getId()).orElseThrow();
			assertThat(saved.getPublisher().getId()).isEqualTo(publisherId);
			assertThat(saved.getTitle()).isEqualTo(book.getTitle());
		}
	}

	@Nested
	@DisplayName("도서 삭제 API")
	class Delete {

		@Test
		@DisplayName("도서를 삭제하면 204를 반환하고 상세정보도 삭제되며 출판사의 도서 수는 한 권 줄어든다")
		void deletesBookAndDetailAndDecreasesPublisherCount() throws Exception {
			// given
			BookDetail detail = detail();
			Book removed = persistBook(publisherId, "Effective Java", "Joshua Bloch", "9780134685991", detail);
			Book firstRemaining = persistBook(publisherId, "Java Puzzlers", "Joshua Bloch", "9780321336781", null);
			Book secondRemaining = persistBook(publisherId, "Code Complete", "Steve McConnell", "9780735619678", null);

			// when
			ResultActions response = mockMvc.perform(delete("/api/books/{id}", removed.getId()));

			// then
			response.andExpect(status().isNoContent())
				.andExpect(content().string(""));
			entityManager.flush();
			entityManager.clear();
			assertThat(bookRepository.findById(removed.getId())).isEmpty();
			assertThat(bookDetailRepository.findById(detail.getId())).isEmpty();
			assertThat(publisherRepository.findById(publisherId)).isPresent();
			assertThat(bookRepository.countByPublisherId(publisherId)).isEqualTo(2L);
			assertThat(bookRepository.findByPublisherId(publisherId)).extracting(Book::getId)
				.containsExactlyInAnyOrder(firstRemaining.getId(), secondRemaining.getId());
		}
	}
}
