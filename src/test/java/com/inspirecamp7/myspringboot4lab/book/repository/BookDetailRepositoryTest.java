package com.inspirecamp7.myspringboot4lab.book.repository;

import static com.inspirecamp7.myspringboot4lab.book.BookTestFixtures.*;
import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.util.ReflectionTestUtils;

import com.inspirecamp7.myspringboot4lab.book.entity.Book;
import com.inspirecamp7.myspringboot4lab.book.entity.BookDetail;
import com.inspirecamp7.myspringboot4lab.book.entity.Publisher;

import jakarta.persistence.EntityManager;

@DataJpaTest
@ActiveProfiles("dev")
@DisplayName("도서 상세정보 저장소")
class BookDetailRepositoryTest {

	@Autowired
	private BookRepository bookRepository;

	@Autowired
	private BookDetailRepository bookDetailRepository;

	@Autowired
	private EntityManager entityManager;

	@Nested
	@DisplayName("도서 저장과 상세정보 연결")
	class Create {

		@Test
		@DisplayName("도서를 저장하면 연결한 상세정보도 저장되고 도서 ID로 조회할 수 있다")
		void savesLinkedDetailWithBook() {
			// given
			Book book = newBook();
			BookDetail detail = detail();
			book.assignBookDetail(detail);

			// when
			Long bookId = bookRepository.saveAndFlush(book).getId();
			entityManager.clear();

			// then
			BookDetail savedDetail = bookDetailRepository.findByBookId(bookId).orElseThrow();
			assertThat(savedDetail.getId()).isNotNull();
			assertThat(savedDetail.getDescription()).isEqualTo(detail.getDescription());
			assertThat(savedDetail.getPageCount()).isEqualTo(detail.getPageCount());
			assertThat(savedDetail.getBook().getId()).isEqualTo(bookId);
		}

		@Test
		@DisplayName("상세정보를 연결하지 않아도 도서를 저장할 수 있으며 상세정보는 조회되지 않는다")
		void savesBookWithoutDetail() {
			// given
			Book book = newBook();

			// when
			Long bookId = bookRepository.saveAndFlush(book).getId();
			entityManager.clear();

			// then
			assertThat(bookRepository.findById(bookId)).hasValueSatisfying(found ->
				assertThat(found.getBookDetail()).isNull());
			assertThat(bookDetailRepository.findByBookId(bookId)).isEmpty();
		}
	}

	@Nested
	@DisplayName("도서와 연결된 상세정보 단건 조회")
	class GetOne {

		@Test
		@DisplayName("상세정보 ID로 조회하면 연결된 도서를 즉시 로딩하고 양방향 관계를 확인할 수 있다")
		void fetchesDetailWithItsBook() {
			// given
			Book book = newBook();
			BookDetail detail = detail();
			book.assignBookDetail(detail);
			bookRepository.saveAndFlush(book);
			entityManager.clear();

			// when
			BookDetail found = bookDetailRepository.findByIdWithBook(detail.getId()).orElseThrow();

			// then
			assertThat(entityManager.getEntityManagerFactory().getPersistenceUnitUtil().isLoaded(found, "book")).isTrue();
			assertThat(found.getBook().getId()).isEqualTo(book.getId());
			assertThat(found.getBook().getBookDetail().getId()).isEqualTo(detail.getId());
		}
	}

	@Nested
	@DisplayName("도서 상세정보 수정")
	class Update {

		@Test
		@DisplayName("상세정보의 소개와 페이지 수를 수정하면 같은 상세정보 ID에 변경값이 저장된다")
		void persistsDetailChanges() {
			// given
			Book book = newBook();
			BookDetail detail = detail();
			book.assignBookDetail(detail);
			bookRepository.saveAndFlush(book);
			entityManager.clear();
			BookDetail managedDetail = bookDetailRepository.findById(detail.getId()).orElseThrow();

			// when
			ReflectionTestUtils.setField(managedDetail, "description", "수정된 도서 소개");
			ReflectionTestUtils.setField(managedDetail, "pageCount", 350);
			entityManager.flush();
			entityManager.clear();

			// then
			BookDetail updated = bookDetailRepository.findByBookId(book.getId()).orElseThrow();
			assertThat(updated.getId()).isEqualTo(detail.getId());
			assertThat(updated.getDescription()).isEqualTo("수정된 도서 소개");
			assertThat(updated.getPageCount()).isEqualTo(350);
		}
	}

	@Nested
	@DisplayName("도서 삭제 시 상세정보 연쇄 삭제")
	class Delete {

		@Test
		@DisplayName("도서를 삭제하면 연결된 상세정보도 삭제되고 소속 출판사는 유지된다")
		void deletesLinkedDetailWhenBookIsDeleted() {
			// given
			Book book = newBook();
			BookDetail detail = detail();
			book.assignBookDetail(detail);
			bookRepository.saveAndFlush(book);
			Long publisherId = book.getPublisher().getId();
			entityManager.clear();

			// when
			bookRepository.deleteById(book.getId());
			entityManager.flush();
			entityManager.clear();

			// then
			assertThat(bookRepository.findById(book.getId())).isEmpty();
			assertThat(bookDetailRepository.findById(detail.getId())).isEmpty();
			assertThat(entityManager.find(Publisher.class, publisherId)).isNotNull();
		}
	}

	private Book newBook() {
		Publisher publisher = publisher("출판사 A");
		entityManager.persist(publisher);
		return book(publisher, "Effective Java", "Joshua Bloch", "9780134685991");
	}
}
