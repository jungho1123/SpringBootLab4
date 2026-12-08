package com.inspirecamp7.myspringboot4lab.book.repository;

import static com.inspirecamp7.myspringboot4lab.book.BookTestFixtures.*;
import static org.assertj.core.api.Assertions.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import com.inspirecamp7.myspringboot4lab.book.entity.Book;
import com.inspirecamp7.myspringboot4lab.book.entity.BookDetail;
import com.inspirecamp7.myspringboot4lab.book.entity.Publisher;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceUnitUtil;

@DataJpaTest
@ActiveProfiles("dev")
@DisplayName("도서 저장소")
class BookRepositoryTest {

	@Autowired
	private BookRepository bookRepository;

	@Autowired
	private EntityManager entityManager;

	private Long publisherAId;
	private Long publisherBId;
	private Long publisherCId;
	private Long firstBookId;
	private Long secondBookId;
	private Long thirdBookId;
	private Long detailId;

	@BeforeEach
	void setUp() {
		Publisher publisherA = publisher("출판사 A");
		Publisher publisherB = publisher("출판사 B");
		Publisher publisherC = publisher("출판사 C");
		entityManager.persist(publisherA);
		entityManager.persist(publisherB);
		entityManager.persist(publisherC);

		BookDetail detail = detail();
		Book first = book(publisherA, "Effective Java", "Joshua Bloch", "9780134685991");
		first.assignBookDetail(detail);
		Book second = book(publisherA, "Java Puzzlers", "Joshua Bloch", "9780321336781");
		Book third = book(publisherB, "Code Complete", "Steve McConnell", "9780735619678");
		entityManager.persist(first);
		entityManager.persist(second);
		entityManager.persist(third);
		entityManager.flush();
		entityManager.clear();

		publisherAId = publisherA.getId();
		publisherBId = publisherB.getId();
		publisherCId = publisherC.getId();
		firstBookId = first.getId();
		secondBookId = second.getId();
		thirdBookId = third.getId();
		detailId = detail.getId();
	}

	@Nested
	@DisplayName("출판사에 연결된 도서 저장")
	class Create {

		@Test
		@DisplayName("출판사를 지정해 도서를 저장하면 ISBN과 출판사 연결이 DB에 유지된다")
		void savesBookWithPublisher() {
			// given
			Publisher publisher = entityManager.find(Publisher.class, publisherCId);
			Book book = book(publisher, "Clean Code", "Robert Martin", "9780132350884");

			// when
			Long id = bookRepository.saveAndFlush(book).getId();
			entityManager.clear();

			// then
			Book found = bookRepository.findById(id).orElseThrow();
			assertThat(found.getIsbn()).isEqualTo(book.getIsbn());
			assertThat(found.getPublisher().getId()).isEqualTo(publisherCId);
		}
	}

	@Nested
	@DisplayName("도서 목록 조회, 검색 및 집계")
	class GetAll {

		@ParameterizedTest(name = "{displayName} [{0}]")
		@ValueSource(strings = {"Joshua", "jOsHuA"})
		@DisplayName("저자 이름 일부로 검색하면 대소문자와 관계없이 일치하는 도서만 반환한다")
		void findsBooksByPartialAuthorIgnoringCase(String keyword) {
			// given
			List<Long> expected = List.of(firstBookId, secondBookId);

			// when
			List<Book> found = bookRepository.findByAuthorContainingIgnoreCase(keyword);

			// then
			assertThat(found).extracting(Book::getId).containsExactlyInAnyOrderElementsOf(expected);
		}

		@ParameterizedTest(name = "{displayName} [{0}]")
		@ValueSource(strings = {"Complete", "cOmPlEtE"})
		@DisplayName("제목 일부로 검색하면 대소문자와 관계없이 일치하는 도서만 반환한다")
		void findsBooksByPartialTitleIgnoringCase(String keyword) {
			// given
			Long expected = thirdBookId;

			// when
			List<Book> found = bookRepository.findByTitleContainingIgnoreCase(keyword);

			// then
			assertThat(found).extracting(Book::getId).containsExactly(expected);
		}

		@Test
		@DisplayName("저자와 제목에 일치하는 도서가 없으면 두 검색 모두 빈 목록을 반환한다")
		void returnsEmptyWhenAuthorAndTitleDoNotMatch() {
			// given
			String keyword = "없는 검색어";

			// when
			List<Book> byAuthor = bookRepository.findByAuthorContainingIgnoreCase(keyword);
			List<Book> byTitle = bookRepository.findByTitleContainingIgnoreCase(keyword);

			// then
			assertThat(byAuthor).isEmpty();
			assertThat(byTitle).isEmpty();
		}

		@Test
		@DisplayName("출판사별 도서 조회는 각 출판사에 소속된 도서만 반환한다")
		void findsOnlyBooksOfRequestedPublisher() {
			// given
			List<Long> expectedForA = List.of(firstBookId, secondBookId);

			// when
			List<Book> booksOfA = bookRepository.findByPublisherId(publisherAId);
			List<Book> booksOfB = bookRepository.findByPublisherId(publisherBId);

			// then
			assertThat(booksOfA).extracting(Book::getId).containsExactlyInAnyOrderElementsOf(expectedForA);
			assertThat(booksOfB).extracting(Book::getId).containsExactly(thirdBookId);
		}

		@Test
		@DisplayName("소속 도서가 없는 출판사의 도서를 조회하면 빈 목록을 반환한다")
		void returnsEmptyListForPublisherWithoutBooks() {
			// given
			Long id = publisherCId;

			// when
			List<Book> found = bookRepository.findByPublisherId(id);

			// then
			assertThat(found).isEmpty();
		}

		@Test
		@DisplayName("출판사별 도서 수를 집계하면 지정한 출판사의 도서만 센다")
		void countsOnlyBooksOfRequestedPublisher() {
			// given
			Long id = publisherAId;

			// when
			Long count = bookRepository.countByPublisherId(id);

			// then
			assertThat(count).isEqualTo(2L);
		}

		@Test
		@DisplayName("소속 도서가 없는 출판사의 도서 수는 0이다")
		void returnsZeroForPublisherWithoutBooks() {
			// given
			Long id = publisherCId;

			// when
			Long count = bookRepository.countByPublisherId(id);

			// then
			assertThat(count).isZero();
		}
	}

	@Nested
	@DisplayName("도서 단건과 연관정보 조회 및 ISBN 존재 여부 확인")
	class GetOne {

		@Test
		@DisplayName("등록된 ISBN으로 조회하면 해당 도서의 ID를 반환한다")
		void findsBookByIsbn() {
			// given
			String isbn = "9780134685991";

			// when
			Optional<Book> found = bookRepository.findByIsbn(isbn);

			// then
			assertThat(found).hasValueSatisfying(book -> assertThat(book.getId()).isEqualTo(firstBookId));
		}

		@Test
		@DisplayName("등록되지 않은 ISBN으로 도서를 조회하면 빈 Optional을 반환한다")
		void returnsEmptyWhenIsbnDoesNotExist() {
			// given
			String isbn = "9780132350884";

			// when
			Optional<Book> found = bookRepository.findByIsbn(isbn);

			// then
			assertThat(found).isEmpty();
		}

		@Test
		@DisplayName("도서 ID로 조회하면 연결된 상세정보를 즉시 로딩한다")
		void fetchesBookDetailByBookId() {
			// given
			PersistenceUnitUtil persistence = entityManager.getEntityManagerFactory().getPersistenceUnitUtil();

			// when
			Book found = bookRepository.findByIdWithBookDetail(firstBookId).orElseThrow();

			// then
			assertThat(persistence.isLoaded(found, "bookDetail")).isTrue();
			assertThat(found.getBookDetail().getId()).isEqualTo(detailId);
		}

		@Test
		@DisplayName("ISBN으로 조회하면 해당 도서와 연결된 상세정보를 즉시 로딩한다")
		void fetchesBookDetailByIsbn() {
			// given
			String isbn = "9780134685991";
			PersistenceUnitUtil persistence = entityManager.getEntityManagerFactory().getPersistenceUnitUtil();

			// when
			Book found = bookRepository.findByIsbnWithBookDetail(isbn).orElseThrow();

			// then
			assertThat(found.getId()).isEqualTo(firstBookId);
			assertThat(persistence.isLoaded(found, "bookDetail")).isTrue();
			assertThat(found.getBookDetail().getId()).isEqualTo(detailId);
		}

		@Test
		@DisplayName("도서 ID로 모든 연관정보를 조회하면 출판사와 상세정보를 즉시 로딩한다")
		void fetchesPublisherAndBookDetailByBookId() {
			// given
			PersistenceUnitUtil persistence = entityManager.getEntityManagerFactory().getPersistenceUnitUtil();

			// when
			Book found = bookRepository.findByIdWithAllDetails(firstBookId).orElseThrow();

			// then
			assertThat(found.getId()).isEqualTo(firstBookId);
			assertThat(persistence.isLoaded(found, "publisher")).isTrue();
			assertThat(persistence.isLoaded(found, "bookDetail")).isTrue();
			assertThat(found.getPublisher().getId()).isEqualTo(publisherAId);
			assertThat(found.getBookDetail().getId()).isEqualTo(detailId);
		}

		@Test
		@DisplayName("상세정보가 없는 도서도 도서 ID로 조회되며 출판사 정보를 반환한다")
		void fetchesPublisherWhenBookDetailIsAbsent() {
			// given
			Long id = secondBookId;

			// when
			Book found = bookRepository.findByIdWithAllDetails(id).orElseThrow();

			// then
			assertThat(found.getId()).isEqualTo(id);
			assertThat(found.getPublisher().getId()).isEqualTo(publisherAId);
			assertThat(found.getBookDetail()).isNull();
		}

		@Test
		@DisplayName("등록된 ISBN의 존재 여부를 확인하면 true를 반환한다")
		void returnsTrueWhenIsbnExists() {
			// given
			String isbn = "9780134685991";

			// when
			boolean exists = bookRepository.existsByIsbn(isbn);

			// then
			assertThat(exists).isTrue();
		}

		@Test
		@DisplayName("등록되지 않은 ISBN의 존재 여부를 확인하면 false를 반환한다")
		void returnsFalseWhenIsbnDoesNotExist() {
			// given
			String isbn = "9780132350884";

			// when
			boolean exists = bookRepository.existsByIsbn(isbn);

			// then
			assertThat(exists).isFalse();
		}
	}
}
