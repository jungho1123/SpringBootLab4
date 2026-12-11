package com.inspirecamp7.myspringboot4lab.book.service;

import static com.inspirecamp7.myspringboot4lab.book.BookTestFixtures.*;
import static org.assertj.core.api.Assertions.*;

import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import com.inspirecamp7.myspringboot4lab.book.dto.response.book.BookResponse;
import com.inspirecamp7.myspringboot4lab.book.dto.response.book.BookSimpleResponse;
import com.inspirecamp7.myspringboot4lab.book.dto.response.publisher.PublisherSummaryResponse;
import com.inspirecamp7.myspringboot4lab.book.entity.Book;
import com.inspirecamp7.myspringboot4lab.book.entity.Publisher;
import com.inspirecamp7.myspringboot4lab.book.repository.PublisherRepository;

import jakarta.persistence.EntityManager;

@DataJpaTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@Import({BookService.class, PublisherService.class})
@ActiveProfiles("dev")
class BookReadQueryTest {

	@Autowired
	private EntityManager entityManager;

	@Autowired
	private BookService bookService;

	@Autowired
	private PublisherService publisherService;

	@Autowired
	private PublisherRepository publisherRepository;

	private Publisher publisher;
	private Statistics statistics;
	private long initialStatementCount;

	@BeforeEach
	void setUp() {
		publisher = publisher("출판사 A");
		Publisher other = publisher("출판사 B");
		entityManager.persist(publisher);
		entityManager.persist(other);
		entityManager.persist(publisher("도서 없는 출판사"));

		Book first = book(publisher, "Effective Java", "Joshua Bloch", "9780134685991");
		first.assignBookDetail(detail());
		entityManager.persist(first);
		entityManager.persist(book(publisher, "Java Puzzlers", "Joshua Bloch", "9780321336781"));
		entityManager.persist(book(other, "Code Complete", "Steve McConnell", "9780735619678"));
		entityManager.flush();
		entityManager.clear();

		statistics = entityManager.getEntityManagerFactory().unwrap(SessionFactory.class).getStatistics();
		initialStatementCount = statistics.getPrepareStatementCount();
	}

	@Test
	void listsBooksWithPublisherCountsInTwoQueries() {
		assertThat(bookService.findAllBooks())
			.extracting(book -> book.publisher().name(), book -> book.publisher().bookCount())
			.containsExactlyInAnyOrder(tuple("출판사 A", 2L), tuple("출판사 A", 2L), tuple("출판사 B", 1L));
		assertQueryCount(2);
	}

	@Test
	void listsPublishersWithBookCountsInOneQuery() {
		assertThat(publisherService.findAllPublishers())
			.extracting(PublisherSummaryResponse::name, PublisherSummaryResponse::bookCount)
			.containsExactlyInAnyOrder(tuple("출판사 A", 2L), tuple("출판사 B", 1L), tuple("도서 없는 출판사", 0L));
		assertQueryCount(1);
	}

	@Test
	void listsBooksOfOnePublisherInTwoQueries() {
		assertThat(publisherService.findBooksByPublisherId(publisher.getId()))
			.extracting(BookResponse::isbn)
			.containsExactlyInAnyOrder("9780134685991", "9780321336781");
		assertQueryCount(2);
	}

	@Test
	void readsPublisherByIdInTwoQueries() {
		var response = publisherService.getPublisherById(publisher.getId());
		assertThat(response.bookCount()).isEqualTo(2L);
		assertThat(response.books()).extracting(BookSimpleResponse::isbn)
			.containsExactlyInAnyOrder("9780134685991", "9780321336781");
		assertQueryCount(2);
	}

	@Test
	void readsPublisherByNameInTwoQueries() {
		var response = publisherService.getPublisherByName(publisher.getName());
		assertThat(response.bookCount()).isEqualTo(2L);
		assertThat(response.books()).extracting(BookSimpleResponse::isbn)
			.containsExactlyInAnyOrder("9780134685991", "9780321336781");
		assertQueryCount(2);
	}

	@Test
	void fetchesPublisherWithBooksInOneQuery() {
		var result = publisherRepository.findByIdWithBooks(publisher.getId()).orElseThrow();
		assertThat(result.getBooks()).extracting(Book::getIsbn)
			.containsExactlyInAnyOrder("9780134685991", "9780321336781");
		assertQueryCount(1);
	}

	private void assertQueryCount(long expected) {
		assertThat(statistics.getPrepareStatementCount() - initialStatementCount).isEqualTo(expected);
	}
}
