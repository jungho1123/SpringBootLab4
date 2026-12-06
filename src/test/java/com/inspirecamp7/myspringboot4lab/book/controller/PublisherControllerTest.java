package com.inspirecamp7.myspringboot4lab.book.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.inspirecamp7.myspringboot4lab.book.entity.Book;
import com.inspirecamp7.myspringboot4lab.book.entity.Publisher;

import jakarta.persistence.EntityManager;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
class PublisherControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private EntityManager entityManager;

	@Test
	void returnsBookCountsInPublisherListAndDetails() throws Exception {
		Publisher publisher = new Publisher("테스트 출판사", LocalDate.of(2000, 1, 1), "서울");
		Publisher emptyPublisher = new Publisher("도서 없는 출판사", LocalDate.of(2000, 1, 1), "서울");
		entityManager.persist(publisher);
		entityManager.persist(emptyPublisher);
		for (int number = 1; number <= 2; number++) {
			entityManager.persist(Book.builder()
				.title("테스트 도서 " + number)
				.author("테스트 저자")
				.isbn("publisher-test-" + number)
				.price(10000)
				.publishDate(LocalDate.of(2025, 1, 1))
				.publisher(publisher)
				.build());
		}
		entityManager.flush();
		entityManager.clear();

		mockMvc.perform(get("/api/publishers"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.data[?(@.id == " + publisher.getId() + ")].bookCount").value(2))
			.andExpect(jsonPath("$.data[?(@.id == " + emptyPublisher.getId() + ")].bookCount").value(0));

		mockMvc.perform(get("/api/publishers/{id}", publisher.getId()))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.data.bookCount").value(2))
			.andExpect(jsonPath("$.data.books.length()").value(2));

		mockMvc.perform(get("/api/publishers/{id}", emptyPublisher.getId()))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.data.bookCount").value(0))
			.andExpect(jsonPath("$.data.books").isEmpty());
	}

	@Test
	void returnsNotFoundForMissingPublisher() throws Exception {
		mockMvc.perform(get("/api/publishers/{id}", Long.MAX_VALUE))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.code").value("PUBLISHER_NOT_FOUND_BY_ID"));
	}
}
