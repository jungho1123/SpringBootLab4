package com.inspirecamp7.myspringboot4lab.book.repository;

import static com.inspirecamp7.myspringboot4lab.book.BookTestFixtures.*;
import static org.assertj.core.api.Assertions.*;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import com.inspirecamp7.myspringboot4lab.book.entity.Book;
import com.inspirecamp7.myspringboot4lab.book.entity.Publisher;

import jakarta.persistence.EntityManager;

@DataJpaTest
@ActiveProfiles("dev")
@DisplayName("출판사 저장소")
class PublisherRepositoryTest {

	@Autowired
	private PublisherRepository publisherRepository;

	@Autowired
	private EntityManager entityManager;

	@Nested
	@DisplayName("출판사 저장")
	class Create {

		@Test
		@DisplayName("출판사를 저장하고 다시 조회하면 이름, 설립일, 주소가 저장한 값과 일치한다")
		void savesPublisherFields() {
			// given
			Publisher publisher = publisher("출판사 A");

			// when
			Long id = publisherRepository.saveAndFlush(publisher).getId();
			entityManager.clear();

			// then
			Publisher found = publisherRepository.findById(id).orElseThrow();
			assertThat(found.getName()).isEqualTo(publisher.getName());
			assertThat(found.getEstablishedDate()).isEqualTo(publisher.getEstablishedDate());
			assertThat(found.getAddress()).isEqualTo(publisher.getAddress());
		}
	}

	@Nested
	@DisplayName("출판사 단건 조회 및 이름 존재 여부 확인")
	class GetOne {

		@Test
		@DisplayName("등록된 이름으로 조회하면 해당 이름의 출판사 ID를 반환한다")
		void findsPublisherByName() {
			// given
			Publisher expected = publisherRepository.save(publisher("출판사 A"));
			publisherRepository.saveAndFlush(publisher("출판사 B"));
			entityManager.clear();

			// when
			Optional<Publisher> found = publisherRepository.findByName(expected.getName());

			// then
			assertThat(found).hasValueSatisfying(publisher -> assertThat(publisher.getId()).isEqualTo(expected.getId()));
		}

		@Test
		@DisplayName("등록되지 않은 이름으로 출판사를 조회하면 빈 Optional을 반환한다")
		void returnsEmptyWhenNameDoesNotExist() {
			// given
			publisherRepository.saveAndFlush(publisher("출판사 A"));

			// when
			Optional<Publisher> found = publisherRepository.findByName("없는 출판사");

			// then
			assertThat(found).isEmpty();
		}

		@Test
		@DisplayName("출판사를 ID로 조회하면 해당 출판사의 도서만 함께 로딩한다")
		void fetchesPublisherWithItsBooks() {
			// given
			Publisher publisherA = publisherRepository.save(publisher("출판사 A"));
			Publisher publisherB = publisherRepository.save(publisher("출판사 B"));
			Book first = book(publisherA, "Effective Java", "Joshua Bloch", "9780134685991");
			Book second = book(publisherA, "Java Concurrency in Practice", "Brian Goetz", "9780321349606");
			entityManager.persist(first);
			entityManager.persist(second);
			entityManager.persist(book(publisherB, "Code Complete", "Steve McConnell", "9780735619678"));
			entityManager.flush();
			entityManager.clear();

			// when
			Publisher found = publisherRepository.findByIdWithBooks(publisherA.getId()).orElseThrow();

			// then
			assertThat(entityManager.getEntityManagerFactory().getPersistenceUnitUtil().isLoaded(found, "books")).isTrue();
			assertThat(found.getBooks()).extracting(Book::getId).containsExactlyInAnyOrder(first.getId(), second.getId());
		}

		@Test
		@DisplayName("소속 도서가 없는 출판사도 ID로 조회되며 빈 도서 목록을 반환한다")
		void fetchesPublisherWithoutBooks() {
			// given
			Publisher publisher = publisherRepository.saveAndFlush(publisher("도서가 없는 출판사"));
			entityManager.clear();

			// when
			Publisher found = publisherRepository.findByIdWithBooks(publisher.getId()).orElseThrow();

			// then
			assertThat(found.getId()).isEqualTo(publisher.getId());
			assertThat(found.getBooks()).isEmpty();
		}

		@Test
		@DisplayName("등록된 출판사 이름의 존재 여부를 확인하면 true를 반환한다")
		void returnsTrueWhenNameExists() {
			// given
			Publisher publisher = publisherRepository.saveAndFlush(publisher("등록된 출판사"));

			// when
			boolean exists = publisherRepository.existsByName(publisher.getName());

			// then
			assertThat(exists).isTrue();
		}

		@Test
		@DisplayName("등록되지 않은 출판사 이름의 존재 여부를 확인하면 false를 반환한다")
		void returnsFalseWhenNameDoesNotExist() {
			// given
			publisherRepository.saveAndFlush(publisher("등록된 출판사"));

			// when
			boolean exists = publisherRepository.existsByName("미등록 출판사");

			// then
			assertThat(exists).isFalse();
		}
	}
}
