package com.inspirecamp7.myspringboot4lab.book.controller;

import static com.inspirecamp7.myspringboot4lab.book.BookTestFixtures.*;
import static org.assertj.core.api.Assertions.*;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import com.inspirecamp7.myspringboot4lab.book.entity.Book;
import com.inspirecamp7.myspringboot4lab.book.entity.Publisher;
import com.inspirecamp7.myspringboot4lab.book.repository.BookRepository;
import com.inspirecamp7.myspringboot4lab.book.repository.PublisherRepository;

import jakarta.persistence.EntityManager;

@SpringBootTest(properties = {
	"spring.datasource.url=jdbc:h2:mem:book_api_test",
	"spring.boot.admin.client.enabled=false"
})
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
@DisplayName("출판사 API")
class PublisherControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private EntityManager entityManager;

	@Autowired
	private PublisherRepository publisherRepository;

	@Autowired
	private BookRepository bookRepository;

	@Nested
	@DisplayName("출판사 등록 API")
	class Create {

		@Test
		@DisplayName("출판사를 등록하면 201 응답에 기본 정보, 도서 수 0, 빈 도서 목록이 포함된다")
		void createsPublisherWithEmptyBookList() throws Exception {
			// given
			String body = publisherJson("새 출판사", "부산");

			// when
			ResultActions response = mockMvc.perform(post("/api/publishers").contentType(MediaType.APPLICATION_JSON)
				.content(body));

			// then
			response.andExpect(status().isCreated())
				.andExpect(jsonPath("$.data.id").isNumber())
				.andExpect(jsonPath("$.data.name").value("새 출판사"))
				.andExpect(jsonPath("$.data.establishedDate").value("2010-05-17"))
				.andExpect(jsonPath("$.data.address").value("부산"))
				.andExpect(jsonPath("$.data.bookCount").value(0))
				.andExpect(jsonPath("$.data.books").isArray())
				.andExpect(jsonPath("$.data.books").isEmpty());
		}

		@Test
		@DisplayName("등록된 이름으로 출판사 등록을 요청하면 409와 중복 메시지를 반환하고 출판사는 추가되지 않는다")
		void rejectsCreationWithDuplicatePublisherName() throws Exception {
			// given
			Publisher existing = persistPublisher("기존 출판사");
			String body = publisherJson(existing.getName(), "부산");

			// when
			ResultActions response = mockMvc.perform(post("/api/publishers").contentType(MediaType.APPLICATION_JSON)
				.content(body));

			// then
			response.andExpect(status().isConflict())
				.andExpect(jsonPath("$.success").value(false))
				.andExpect(jsonPath("$.code").value("PUBLISHER_DUPLICATE_NAME"))
				.andExpect(jsonPath("$.message").value("이미 존재 하는 출판사 이름입니다."));
			assertThat(publisherRepository.findAll()).extracting(Publisher::getId).containsExactly(existing.getId());
		}
	}

	@Nested
	@DisplayName("출판사 목록 및 출판사별 도서 목록 조회 API")
	class GetAll {

		@Test
		@DisplayName("전체 출판사를 조회하면 200 응답에 기본 정보와 출판사별 도서 수가 포함된다")
		void listsPublishersWithBasicFieldsAndBookCounts() throws Exception {
			// given
			Publisher publisher = persistPublisher("출판사 A");
			Publisher emptyPublisher = persistPublisher("출판사 B");
			entityManager.persist(book(publisher, "Effective Java", "Joshua Bloch", "9780134685991"));
			entityManager.persist(book(publisher, "Java Puzzlers", "Joshua Bloch", "9780321336781"));
			entityManager.flush();
			entityManager.clear();

			// when
			ResultActions response = mockMvc.perform(get("/api/publishers"));

			// then
			String withBooks = "$.data[?(@.id == " + publisher.getId() + ")]";
			String withoutBooks = "$.data[?(@.id == " + emptyPublisher.getId() + ")]";
			response.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.length()").value(2))
				.andExpect(jsonPath(withBooks + ".name").value(contains(publisher.getName())))
				.andExpect(jsonPath(withBooks + ".establishedDate").value(contains("2000-01-01")))
				.andExpect(jsonPath(withBooks + ".address").value(contains("서울")))
				.andExpect(jsonPath(withBooks + ".bookCount").value(contains(2)))
				.andExpect(jsonPath(withoutBooks + ".bookCount").value(contains(0)));
		}

		@Test
		@DisplayName("출판사별 도서 목록 API는 200 응답에 요청한 출판사의 도서만 반환한다")
		void listsOnlyBooksOfRequestedPublisher() throws Exception {
			// given
			Publisher publisher = persistPublisher("출판사 A");
			Publisher other = persistPublisher("출판사 B");
			Book first = book(publisher, "Effective Java", "Joshua Bloch", "9780134685991");
			Book second = book(publisher, "Java Puzzlers", "Joshua Bloch", "9780321336781");
			entityManager.persist(first);
			entityManager.persist(second);
			entityManager.persist(book(other, "Code Complete", "Steve McConnell", "9780735619678"));
			entityManager.flush();
			entityManager.clear();

			// when
			ResultActions response = mockMvc.perform(get("/api/publishers/{id}/books", publisher.getId()));

			// then
			response.andExpect(status().isOk())
				.andExpect(jsonPath("$.data[*].isbn").value(containsInAnyOrder(first.getIsbn(), second.getIsbn())))
				.andExpect(jsonPath("$.data[0].publisher.id").value(publisher.getId()))
				.andExpect(jsonPath("$.data[1].publisher.id").value(publisher.getId()));
		}
	}

	@Nested
	@DisplayName("ID 또는 이름으로 출판사 단건 조회 API")
	class GetOne {

		@Test
		@DisplayName("출판사를 ID로 조회하면 200 응답에 출판사 기본 정보와 소속 도서 목록이 포함된다")
		void getsPublisherByIdWithItsBooks() throws Exception {
			// given
			Publisher publisher = persistPublisher("출판사 A");
			Book book = book(publisher, "Effective Java", "Joshua Bloch", "9780134685991");
			entityManager.persist(book);
			entityManager.flush();
			entityManager.clear();

			// when
			ResultActions response = mockMvc.perform(get("/api/publishers/{id}", publisher.getId()));

			// then
			response.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.id").value(publisher.getId()))
				.andExpect(jsonPath("$.data.name").value(publisher.getName()))
				.andExpect(jsonPath("$.data.establishedDate").value("2000-01-01"))
				.andExpect(jsonPath("$.data.address").value("서울"))
				.andExpect(jsonPath("$.data.bookCount").value(1))
				.andExpect(jsonPath("$.data.books.length()").value(1))
				.andExpect(jsonPath("$.data.books[0].isbn").value(book.getIsbn()));
		}

		@Test
		@DisplayName("출판사를 이름으로 조회하면 200 응답에 요청한 이름의 출판사 ID와 이름이 포함된다")
		void getsPublisherByName() throws Exception {
			// given
			Publisher publisher = persistPublisher("출판사 A");
			entityManager.flush();
			entityManager.clear();

			// when
			ResultActions response = mockMvc.perform(get("/api/publishers/name/{name}", publisher.getName()));

			// then
			response.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.id").value(publisher.getId()))
				.andExpect(jsonPath("$.data.name").value(publisher.getName()));
		}

		@Test
		@DisplayName("존재하지 않는 출판사 ID로 조회하면 404와 출판사 미존재 코드 및 메시지를 반환한다")
		void returnsNotFoundForMissingPublisher() throws Exception {
			// given
			Long missingId = Long.MAX_VALUE;

			// when
			ResultActions response = mockMvc.perform(get("/api/publishers/{id}", missingId));

			// then
			response.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.success").value(false))
				.andExpect(jsonPath("$.code").value("PUBLISHER_NOT_FOUND_BY_ID"))
				.andExpect(jsonPath("$.message").value("해당 ID에 맞는 출판사를 찾지 못했습니다."));
		}

		@Test
		@DisplayName("소속 도서가 없는 출판사를 조회하면 200 응답에 도서 수 0과 빈 도서 목록이 포함된다")
		void getsPublisherWithoutBooks() throws Exception {
			// given
			Publisher publisher = persistPublisher("도서 없는 출판사");
			entityManager.flush();
			entityManager.clear();

			// when
			ResultActions response = mockMvc.perform(get("/api/publishers/{id}", publisher.getId()));

			// then
			response.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.id").value(publisher.getId()))
				.andExpect(jsonPath("$.data.bookCount").value(0))
				.andExpect(jsonPath("$.data.books").isArray())
				.andExpect(jsonPath("$.data.books").isEmpty());
		}
	}

	@Nested
	@DisplayName("출판사 정보 수정 API")
	class Update {

		@Test
		@DisplayName("사용하지 않는 이름으로 수정하면 200 응답에 변경된 기본 정보가 포함되고 새 이름으로 조회된다")
		void updatesPublisherToAnUnusedName() throws Exception {
			// given
			Publisher publisher = persistPublisher("출판사 A");
			persistPublisher("출판사 B");
			String body = publisherJson("출판사 C", "부산");

			// when
			ResultActions response = mockMvc.perform(put("/api/publishers/{id}", publisher.getId())
				.contentType(MediaType.APPLICATION_JSON).content(body));

			// then
			response.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.id").value(publisher.getId()))
				.andExpect(jsonPath("$.data.name").value("출판사 C"))
				.andExpect(jsonPath("$.data.establishedDate").value("2010-05-17"))
				.andExpect(jsonPath("$.data.address").value("부산"));
			entityManager.flush();
			entityManager.clear();
			assertThat(publisherRepository.findByName("출판사 C")).hasValueSatisfying(found ->
				assertThat(found.getId()).isEqualTo(publisher.getId()));
		}

		@Test
		@DisplayName("기존 이름을 그대로 두고 출판사 주소를 수정하면 200 응답을 반환하고 주소가 저장된다")
		void updatesPublisherWhileKeepingItsOwnName() throws Exception {
			// given
			Publisher publisher = persistPublisher("출판사 A");
			String body = publisherJson(publisher.getName(), "부산");

			// when
			ResultActions response = mockMvc.perform(put("/api/publishers/{id}", publisher.getId())
				.contentType(MediaType.APPLICATION_JSON).content(body));

			// then
			response.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.name").value(publisher.getName()))
				.andExpect(jsonPath("$.data.address").value("부산"));
			entityManager.flush();
			entityManager.clear();
			assertThat(publisherRepository.findById(publisher.getId()).orElseThrow().getAddress()).isEqualTo("부산");
		}

		@Test
		@DisplayName("다른 출판사의 이름으로 변경을 요청하면 409를 반환하고 기존 이름과 주소가 유지된다")
		void rejectsUpdateToAnotherPublishersName() throws Exception {
			// given
			Publisher publisher = persistPublisher("출판사 A");
			Publisher other = persistPublisher("출판사 B");
			String body = publisherJson(other.getName(), "부산");

			// when
			ResultActions response = mockMvc.perform(put("/api/publishers/{id}", publisher.getId())
				.contentType(MediaType.APPLICATION_JSON).content(body));

			// then
			response.andExpect(status().isConflict())
				.andExpect(jsonPath("$.code").value("PUBLISHER_DUPLICATE_NAME"));
			entityManager.flush();
			entityManager.clear();
			Publisher saved = publisherRepository.findById(publisher.getId()).orElseThrow();
			assertThat(saved.getName()).isEqualTo("출판사 A");
			assertThat(saved.getAddress()).isEqualTo("서울");
		}

		@Test
		@DisplayName("존재하지 않는 출판사 ID로 수정을 요청하면 404를 반환하고 새 출판사를 생성하지 않는다")
		void rejectsUpdateToMissingPublisher() throws Exception {
			// given
			Long missingId = Long.MAX_VALUE;
			String body = publisherJson("새 출판사", "부산");

			// when
			ResultActions response = mockMvc.perform(put("/api/publishers/{id}", missingId)
				.contentType(MediaType.APPLICATION_JSON).content(body));

			// then
			response.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("PUBLISHER_NOT_FOUND_BY_ID"));
			assertThat(publisherRepository.existsByName("새 출판사")).isFalse();
		}
	}

	@Nested
	@DisplayName("출판사 삭제 API")
	class Delete {

		@Test
		@DisplayName("소속 도서가 없는 출판사를 삭제하면 빈 본문의 204를 반환하고 출판사가 DB에서 제거된다")
		void deletesPublisherWithoutBooks() throws Exception {
			// given
			Publisher publisher = persistPublisher("도서 없는 출판사");
			entityManager.flush();
			entityManager.clear();

			// when
			ResultActions response = mockMvc.perform(delete("/api/publishers/{id}", publisher.getId()));

			// then
			response.andExpect(status().isNoContent())
				.andExpect(content().string(""));
			entityManager.flush();
			entityManager.clear();
			assertThat(publisherRepository.findById(publisher.getId())).isEmpty();
		}

		@Test
		@DisplayName("소속 도서가 있는 출판사의 삭제를 요청하면 409를 반환하고 출판사와 도서를 보존한다")
		void rejectsDeletionOfPublisherWithBooksAndPreservesBoth() throws Exception {
			// given
			Publisher publisher = persistPublisher("출판사 A");
			Book first = book(publisher, "Effective Java", "Joshua Bloch", "9780134685991");
			Book second = book(publisher, "Java Puzzlers", "Joshua Bloch", "9780321336781");
			entityManager.persist(first);
			entityManager.persist(second);
			entityManager.flush();
			entityManager.clear();

			// when
			ResultActions response = mockMvc.perform(delete("/api/publishers/{id}", publisher.getId()));

			// then
			response.andExpect(status().isConflict())
				.andExpect(jsonPath("$.success").value(false))
				.andExpect(jsonPath("$.code").isNotEmpty())
				.andExpect(jsonPath("$.message").isNotEmpty());
			entityManager.flush();
			entityManager.clear();
			assertThat(publisherRepository.findById(publisher.getId())).isPresent();
			assertThat(bookRepository.findByPublisherId(publisher.getId())).extracting(Book::getId)
				.containsExactlyInAnyOrder(first.getId(), second.getId());
		}

		@Test
		@DisplayName("존재하지 않는 출판사 ID로 삭제를 요청하면 404와 출판사 미존재 코드를 반환한다")
		void rejectsDeletionOfMissingPublisher() throws Exception {
			// given
			Long missingId = Long.MAX_VALUE;

			// when
			ResultActions response = mockMvc.perform(delete("/api/publishers/{id}", missingId));

			// then
			response.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("PUBLISHER_NOT_FOUND_BY_ID"));
		}
	}

	private Publisher persistPublisher(String name) {
		Publisher publisher = publisher(name);
		entityManager.persist(publisher);
		return publisher;
	}

	private String publisherJson(String name, String address) {
		return """
			{
			  "name": "%s",
			  "establishedDate": "2010-05-17",
			  "address": "%s"
			}
			""".formatted(name, address);
	}
}
