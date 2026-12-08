package com.inspirecamp7.myspringboot4lab.book.service;

import static com.inspirecamp7.myspringboot4lab.book.BookTestFixtures.*;
import static org.assertj.core.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import com.inspirecamp7.myspringboot4lab.book.dto.request.BookCreateRequest;
import com.inspirecamp7.myspringboot4lab.book.dto.request.BookDetailCreateRequest;
import com.inspirecamp7.myspringboot4lab.book.dto.request.BookUpdateRequest;
import com.inspirecamp7.myspringboot4lab.book.dto.response.book.BookResponse;
import com.inspirecamp7.myspringboot4lab.book.dto.response.book.BookWithCountResponse;
import com.inspirecamp7.myspringboot4lab.book.entity.Book;
import com.inspirecamp7.myspringboot4lab.book.entity.Publisher;
import com.inspirecamp7.myspringboot4lab.book.global.exception.code.ErrorCode;
import com.inspirecamp7.myspringboot4lab.book.global.exception.custom.BusinessException;
import com.inspirecamp7.myspringboot4lab.book.repository.BookRepository;

import jakarta.persistence.EntityManager;

@DataJpaTest
@ActiveProfiles("dev")
@Import({BookService.class, PublisherService.class})
@DisplayName("도서 서비스")
class BookServiceTest {

	@Autowired
	private BookService bookService;

	@Autowired
	private BookRepository bookRepository;

	@Autowired
	private EntityManager entityManager;

	private Long publisherId;

	@BeforeEach
	void setUp() {
		Publisher publisher = publisher("출판사 A");
		entityManager.persist(publisher);
		publisherId = publisher.getId();
	}

	private Book persistBook(String title, String author, String isbn, boolean withDetail) {
		Publisher publisher = entityManager.find(Publisher.class, publisherId);
		Book book = book(publisher, title, author, isbn);
		if (withDetail) {
			book.assignBookDetail(detail());
		}
		entityManager.persist(book);
		entityManager.flush();
		entityManager.clear();
		return book;
	}

	private BookCreateRequest newBookRequest(Long publisherId, BookDetailCreateRequest detail) {
		return new BookCreateRequest("새 도서", "저자", "9780132350884", 12000, LocalDate.of(2020, 1, 1),
			publisherId, detail);
	}

	@Nested
	@DisplayName("도서 생성과 출판사·ISBN 검증")
	class Create {

		@Test
		@DisplayName("상세정보를 포함해 도서를 등록하면 출판사와 상세정보가 연결되어 저장된다")
		void createsBookWithDetail() {
			// given
			BookDetailCreateRequest detail = new BookDetailCreateRequest("개정판 소개", "한국어", 350, "출판사 A", null, "2판");
			BookCreateRequest request = newBookRequest(publisherId, detail);

			// when
			BookResponse created = bookService.createBook(request);
			entityManager.flush();
			entityManager.clear();

			// then
			Book saved = bookRepository.findByIdWithAllDetails(created.id()).orElseThrow();
			assertThat(saved.getIsbn()).isEqualTo(request.isbn());
			assertThat(saved.getPublisher().getId()).isEqualTo(publisherId);
			assertThat(saved.getBookDetail().getDescription()).isEqualTo(detail.description());
			assertThat(saved.getBookDetail().getPageCount()).isEqualTo(detail.pageCount());
			assertThat(created.bookDetail().id()).isEqualTo(saved.getBookDetail().getId());
		}

		@Test
		@DisplayName("상세정보를 생략해 도서를 등록하면 출판사가 연결되고 상세정보는 null이다")
		void createsBookWithoutDetail() {
			// given
			BookCreateRequest request = newBookRequest(publisherId, null);

			// when
			BookResponse created = bookService.createBook(request);

			// then
			assertThat(created.id()).isNotNull();
			assertThat(created.publisher().id()).isEqualTo(publisherId);
			assertThat(created.bookDetail()).isNull();
		}

		@Test
		@DisplayName("존재하지 않는 출판사로 도서 등록을 요청하면 출판사 미존재 예외가 발생하고 도서는 저장되지 않는다")
		void rejectsCreationWithMissingPublisher() {
			// given
			BookCreateRequest request = newBookRequest(Long.MAX_VALUE, null);

			// when
			Throwable thrown = catchThrowable(() -> bookService.createBook(request));

			// then
			assertThat(thrown).isInstanceOfSatisfying(BusinessException.class,
				error -> assertThat(error.getErrorCode()).isEqualTo(ErrorCode.PUBLISHER_NOT_FOUND_BY_ID));
			assertThat(bookRepository.existsByIsbn(request.isbn())).isFalse();
		}

		@Test
		@DisplayName("등록된 ISBN으로 도서 등록을 요청하면 ISBN 중복 예외가 발생하고 기존 도서만 남는다")
		void rejectsCreationWithDuplicateIsbn() {
			// given
			BookCreateRequest request = newBookRequest(publisherId, null);
			Book existing = persistBook("기존 도서", "기존 저자", request.isbn(), false);

			// when
			Throwable thrown = catchThrowable(() -> bookService.createBook(request));

			// then
			assertThat(thrown).isInstanceOfSatisfying(BusinessException.class,
				error -> assertThat(error.getErrorCode()).isEqualTo(ErrorCode.ERROR_ALREADY_EXISTS_ISBN));
			assertThat(bookRepository.findAll()).extracting(Book::getId).containsExactly(existing.getId());
		}
	}

	@Nested
	@DisplayName("도서 목록 조회 및 저자·제목 검색")
	class GetAll {

		@Test
		@DisplayName("전체 도서를 조회하면 출판사별 도서 수와 등록된 상세정보를 함께 반환한다")
		void listsBooksWithTheirPublisherCountsAndDetails() {
			// given
			Book first = persistBook("Effective Java", "Joshua Bloch", "9780134685991", true);
			Book second = persistBook("Java Puzzlers", "Joshua Bloch", "9780321336781", false);

			// when
			List<BookWithCountResponse> found = bookService.findAllBooks();

			// then
			assertThat(found).extracting(BookWithCountResponse::id)
				.containsExactlyInAnyOrder(first.getId(), second.getId());
			assertThat(found).allSatisfy(book -> {
				assertThat(book.publisher().id()).isEqualTo(publisherId);
				assertThat(book.publisher().bookCount()).isEqualTo(2L);
			});
			assertThat(found).filteredOn(book -> book.id().equals(first.getId())).singleElement().satisfies(book ->
				assertThat(book.bookDetail().description()).isEqualTo(first.getBookDetail().getDescription()));
		}

		@Test
		@DisplayName("저자 이름의 일부를 다른 대소문자로 검색해도 일치하는 도서만 반환한다")
		void searchesBooksByPartialAuthorName() {
			// given
			Book expected = persistBook("Effective Java", "Joshua Bloch", "9780134685991", false);
			persistBook("Code Complete", "Steve McConnell", "9780735619678", false);

			// when
			List<BookResponse> found = bookService.getBooksByAuthor("jOsHuA");

			// then
			assertThat(found).extracting(BookResponse::id).containsExactly(expected.getId());
		}

		@Test
		@DisplayName("제목 일부로 검색하면 일치하는 도서만 반환한다")
		void searchesBooksByPartialTitle() {
			// given
			Book expected = persistBook("Code Complete", "Steve McConnell", "9780735619678", false);
			persistBook("Effective Java", "Joshua Bloch", "9780134685991", false);

			// when
			List<BookResponse> found = bookService.getBooksByTitle("Complete");

			// then
			assertThat(found).extracting(BookResponse::id).containsExactly(expected.getId());
		}
	}

	@Nested
	@DisplayName("ID 또는 ISBN으로 도서 단건 조회")
	class GetOne {

		@Test
		@DisplayName("등록된 ID로 도서를 조회하면 도서 ID, 출판사 ID, 상세정보 ID를 반환한다")
		void getsBookWithPublisherAndDetailById() {
			// given
			Book expected = persistBook("Effective Java", "Joshua Bloch", "9780134685991", true);

			// when
			BookResponse found = bookService.getBookById(expected.getId());

			// then
			assertThat(found.id()).isEqualTo(expected.getId());
			assertThat(found.publisher().id()).isEqualTo(publisherId);
			assertThat(found.bookDetail().id()).isEqualTo(expected.getBookDetail().getId());
		}

		@Test
		@DisplayName("존재하지 않는 ID로 도서를 조회하면 도서 미존재 예외가 발생한다")
		void rejectsLookupByMissingBookId() {
			// given
			Long missingId = Long.MAX_VALUE;

			// when
			Throwable thrown = catchThrowable(() -> bookService.getBookById(missingId));

			// then
			assertThat(thrown).isInstanceOfSatisfying(BusinessException.class,
				error -> assertThat(error.getErrorCode()).isEqualTo(ErrorCode.BOOK_NOT_FOUND_BY_ID));
		}

		@Test
		@DisplayName("등록된 ISBN으로 도서를 조회하면 해당 도서의 ID와 ISBN을 반환한다")
		void getsBookByIsbn() {
			// given
			Book expected = persistBook("Effective Java", "Joshua Bloch", "9780134685991", true);

			// when
			BookResponse found = bookService.getBookByIsbn(expected.getIsbn());

			// then
			assertThat(found.id()).isEqualTo(expected.getId());
			assertThat(found.isbn()).isEqualTo(expected.getIsbn());
		}

		@Test
		@DisplayName("등록되지 않은 ISBN으로 도서를 조회하면 도서 미존재 예외가 발생한다")
		void rejectsLookupByMissingIsbn() {
			// given
			String missingIsbn = "9780134685991";

			// when
			Throwable thrown = catchThrowable(() -> bookService.getBookByIsbn(missingIsbn));

			// then
			assertThat(thrown).isInstanceOfSatisfying(BusinessException.class,
				error -> assertThat(error.getErrorCode()).isEqualTo(ErrorCode.BOOK_NOT_FOUND_BY_ISBN));
		}
	}

	@Nested
	@DisplayName("도서 기본 정보 수정")
	class Update {

		@Test
		@DisplayName("도서의 제목, 저자, 가격, 발행일을 수정하면 변경한 값이 DB에 반영된다")
		void updatesBasicBookFields() {
			// given
			Book existing = persistBook("기존 제목", "기존 저자", "9780134685991", false);
			BookUpdateRequest request = new BookUpdateRequest("새 제목", "새 저자", null, 15000, LocalDate.of(2021, 2, 3));

			// when
			BookResponse updated = bookService.updateBook(existing.getId(), request);
			entityManager.flush();
			entityManager.clear();

			// then
			Book saved = bookRepository.findById(existing.getId()).orElseThrow();
			assertThat(updated.id()).isEqualTo(saved.getId());
			assertThat(saved.getTitle()).isEqualTo(request.title());
			assertThat(saved.getAuthor()).isEqualTo(request.author());
			assertThat(saved.getPrice()).isEqualTo(request.price());
			assertThat(saved.getPublishDate()).isEqualTo(request.publishDate());
		}

		@Test
		@DisplayName("도서 제목을 수정하면 제목은 바뀌고 기존 ISBN은 유지된다")
		void retainsIsbnWhenUpdatingOtherFields() {
			// given
			Book existing = persistBook("기존 제목", "기존 저자", "9780134685991", false);
			BookUpdateRequest request = new BookUpdateRequest("새 제목", null, null, null, null);

			// when
			BookResponse updated = bookService.updateBook(existing.getId(), request);

			// then
			assertThat(updated.title()).isEqualTo(request.title());
			assertThat(updated.isbn()).isEqualTo(existing.getIsbn());
		}

		@Test
		@DisplayName("존재하지 않는 ID로 도서 수정을 요청하면 도서 미존재 예외가 발생한다")
		void rejectsUpdateOfMissingBook() {
			// given
			Long missingId = Long.MAX_VALUE;
			BookUpdateRequest request = new BookUpdateRequest("새 제목", null, null, null, null);

			// when
			Throwable thrown = catchThrowable(() -> bookService.updateBook(missingId, request));

			// then
			assertThat(thrown).isInstanceOfSatisfying(BusinessException.class,
				error -> assertThat(error.getErrorCode()).isEqualTo(ErrorCode.BOOK_NOT_FOUND_BY_ID));
		}
	}

	@Nested
	@DisplayName("도서 삭제와 미존재 예외 처리")
	class Delete {

		@Test
		@DisplayName("등록된 도서를 삭제하면 같은 ID로 더 이상 조회되지 않는다")
		void deletesBook() {
			// given
			Book existing = persistBook("삭제할 도서", "저자", "9780134685991", false);

			// when
			bookService.deleteBook(existing.getId());
			entityManager.flush();
			entityManager.clear();

			// then
			assertThat(bookRepository.findById(existing.getId())).isEmpty();
		}

		@Test
		@DisplayName("존재하지 않는 ID로 도서 삭제를 요청하면 도서 미존재 예외가 발생한다")
		void rejectsDeletionOfMissingBook() {
			// given
			Long missingId = Long.MAX_VALUE;

			// when
			Throwable thrown = catchThrowable(() -> bookService.deleteBook(missingId));

			// then
			assertThat(thrown).isInstanceOfSatisfying(BusinessException.class,
				error -> assertThat(error.getErrorCode()).isEqualTo(ErrorCode.BOOK_NOT_FOUND_BY_ID));
		}
	}
}
