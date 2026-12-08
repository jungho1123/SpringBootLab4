package com.inspirecamp7.myspringboot4lab.book.service;

import static com.inspirecamp7.myspringboot4lab.book.BookTestFixtures.*;
import static org.assertj.core.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import com.inspirecamp7.myspringboot4lab.book.dto.request.PublisherCreateRequest;
import com.inspirecamp7.myspringboot4lab.book.dto.response.book.BookResponse;
import com.inspirecamp7.myspringboot4lab.book.dto.response.book.BookSimpleResponse;
import com.inspirecamp7.myspringboot4lab.book.dto.response.publisher.PublisherResponse;
import com.inspirecamp7.myspringboot4lab.book.dto.response.publisher.PublisherSummaryResponse;
import com.inspirecamp7.myspringboot4lab.book.entity.Book;
import com.inspirecamp7.myspringboot4lab.book.entity.Publisher;
import com.inspirecamp7.myspringboot4lab.book.global.exception.code.ErrorCode;
import com.inspirecamp7.myspringboot4lab.book.global.exception.custom.BusinessException;
import com.inspirecamp7.myspringboot4lab.book.repository.PublisherRepository;

import jakarta.persistence.EntityManager;

@DataJpaTest
@ActiveProfiles("dev")
@Import({BookService.class, PublisherService.class})
@DisplayName("출판사 서비스")
class PublisherServiceTest {

	@Autowired
	private PublisherService publisherService;

	@Autowired
	private PublisherRepository publisherRepository;

	@Autowired
	private EntityManager entityManager;

	@Nested
	@DisplayName("출판사 생성과 이름 중복 처리")
	class Create {

		@Test
		@DisplayName("사용하지 않는 이름으로 출판사를 생성하면 기본 정보가 저장되고 도서 수는 0이다")
		void createsPublisherWithUniqueName() {
			// given
			PublisherCreateRequest request = new PublisherCreateRequest("새 출판사", LocalDate.of(2010, 5, 17), "부산");

			// when
			PublisherResponse created = publisherService.createPublisher(request);
			entityManager.flush();
			entityManager.clear();

			// then
			Publisher saved = publisherRepository.findById(created.simpleResponse().id()).orElseThrow();
			assertThat(saved.getName()).isEqualTo(request.name());
			assertThat(saved.getEstablishedDate()).isEqualTo(request.establishedDate());
			assertThat(saved.getAddress()).isEqualTo(request.address());
			assertThat(created.bookCount()).isZero();
			assertThat(created.books()).isEmpty();
		}

		@Test
		@DisplayName("등록된 이름으로 출판사 생성을 요청하면 중복 예외가 발생하고 기존 출판사만 남는다")
		void rejectsCreationWithDuplicatePublisherName() {
			// given
			Publisher existing = persistPublisher("기존 출판사");
			PublisherCreateRequest request = new PublisherCreateRequest(existing.getName(), existing.getEstablishedDate(), "부산");

			// when
			Throwable thrown = catchThrowable(() -> publisherService.createPublisher(request));

			// then
			assertThat(thrown).isInstanceOfSatisfying(BusinessException.class,
				error -> assertThat(error.getErrorCode()).isEqualTo(ErrorCode.PUBLISHER_DUPLICATE_NAME));
			assertThat(publisherRepository.findAll()).extracting(Publisher::getId).containsExactly(existing.getId());
		}
	}

	@Nested
	@DisplayName("출판사 목록과 출판사별 도서 목록 조회")
	class GetAll {

		@Test
		@DisplayName("전체 출판사를 조회하면 출판사별 도서 수를 반환하며 소속 도서가 없으면 0으로 표시한다")
		void listsPublishersWithTheirBookCounts() {
			// given
			Publisher withBooks = persistPublisher("출판사 A");
			Publisher withoutBooks = persistPublisher("출판사 B");
			entityManager.persist(book(withBooks, "Effective Java", "Joshua Bloch", "9780134685991"));
			entityManager.persist(book(withBooks, "Java Puzzlers", "Joshua Bloch", "9780321336781"));
			entityManager.flush();
			entityManager.clear();

			// when
			List<PublisherSummaryResponse> found = publisherService.findAllPublishers();

			// then
			assertThat(found).extracting(PublisherSummaryResponse::id, PublisherSummaryResponse::bookCount)
				.containsExactlyInAnyOrder(tuple(withBooks.getId(), 2L), tuple(withoutBooks.getId(), 0L));
		}

		@Test
		@DisplayName("출판사 ID로 도서 목록을 조회하면 해당 출판사에 소속된 도서만 반환한다")
		void listsOnlyBooksOfRequestedPublisher() {
			// given
			Publisher expected = persistPublisher("출판사 A");
			Publisher other = persistPublisher("출판사 B");
			Book book = book(expected, "Effective Java", "Joshua Bloch", "9780134685991");
			entityManager.persist(book);
			entityManager.persist(book(other, "Code Complete", "Steve McConnell", "9780735619678"));
			entityManager.flush();
			entityManager.clear();

			// when
			List<BookResponse> found = publisherService.findBooksByPublisherId(expected.getId());

			// then
			assertThat(found).extracting(BookResponse::id).containsExactly(book.getId());
			assertThat(found.get(0).publisher().id()).isEqualTo(expected.getId());
		}
	}

	@Nested
	@DisplayName("ID 또는 이름으로 출판사 단건 조회")
	class GetOne {

		@Test
		@DisplayName("출판사를 ID로 조회하면 출판사 ID, 도서 수, 소속 도서 목록을 반환한다")
		void getsPublisherWithBooksById() {
			// given
			Publisher publisher = persistPublisher("출판사 A");
			Book book = book(publisher, "Effective Java", "Joshua Bloch", "9780134685991");
			entityManager.persist(book);
			entityManager.flush();
			entityManager.clear();

			// when
			PublisherResponse found = publisherService.getPublisherById(publisher.getId());

			// then
			assertThat(found.simpleResponse().id()).isEqualTo(publisher.getId());
			assertThat(found.bookCount()).isEqualTo(1L);
			assertThat(found.books()).extracting(BookSimpleResponse::id).containsExactly(book.getId());
		}

		@Test
		@DisplayName("존재하지 않는 ID로 출판사를 조회하면 출판사 미존재 예외가 발생한다")
		void rejectsLookupByMissingPublisherId() {
			// given
			Long missingId = Long.MAX_VALUE;

			// when
			Throwable thrown = catchThrowable(() -> publisherService.getPublisherById(missingId));

			// then
			assertThat(thrown).isInstanceOfSatisfying(BusinessException.class,
				error -> assertThat(error.getErrorCode()).isEqualTo(ErrorCode.PUBLISHER_NOT_FOUND_BY_ID));
		}

		@Test
		@DisplayName("등록된 이름으로 출판사를 조회하면 해당 출판사 정보와 빈 도서 목록을 반환한다")
		void getsPublisherByName() {
			// given
			Publisher expected = persistPublisher("출판사 A");
			entityManager.flush();
			entityManager.clear();

			// when
			PublisherResponse found = publisherService.getPublisherByName(expected.getName());

			// then
			assertThat(found.simpleResponse().id()).isEqualTo(expected.getId());
			assertThat(found.simpleResponse().name()).isEqualTo(expected.getName());
			assertThat(found.bookCount()).isZero();
			assertThat(found.books()).isEmpty();
		}

		@Test
		@DisplayName("등록되지 않은 이름으로 출판사를 조회하면 출판사 미존재 예외가 발생한다")
		void rejectsLookupByMissingPublisherName() {
			// given
			String missingName = "없는 출판사";

			// when
			Throwable thrown = catchThrowable(() -> publisherService.getPublisherByName(missingName));

			// then
			assertThat(thrown).isInstanceOfSatisfying(BusinessException.class,
				error -> assertThat(error.getErrorCode()).isEqualTo(ErrorCode.PUBLISHER_NOT_FOUND_BY_NAME));
		}
	}

	private Publisher persistPublisher(String name) {
		Publisher publisher = publisher(name);
		entityManager.persist(publisher);
		return publisher;
	}
}
