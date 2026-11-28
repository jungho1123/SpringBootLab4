package com.inspirecamp7.myspringboot4lab.book.repository;
import jakarta.persistence.EntityManager;
import com.inspirecamp7.myspringboot4lab.book.entity.Book;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("dev")
@Transactional
class BookRepositoryTest {
    private final BookRepository bookRepository;
    private final EntityManager entityManager;
    @Autowired
    public BookRepositoryTest(BookRepository bookRepository, EntityManager entityManager) {
        this.bookRepository = bookRepository;
        this.entityManager = entityManager;
    }

    @Test
    @DisplayName("책을 생성한다.")
    void createBook() {
        //given
        Book book = Book.builder()
                .title("도서추가")
                .author("박정호")
                .isbn("1123")
                .price(30000)
                .publishDate(LocalDate.of(2001, 11, 23)).build();
        //when
        Book savedBook = bookRepository.save(book);
        //then
        assertNotNull(savedBook);
        assertThat(savedBook.getId()).isNotNull();
        assertThat(savedBook.getTitle()).isEqualTo(book.getTitle());
        assertThat(savedBook.getAuthor()).isEqualTo(book.getAuthor());
        assertThat(savedBook.getIsbn()).isEqualTo(book.getIsbn());
        assertThat(savedBook.getPrice()).isEqualTo(book.getPrice());
        assertThat(savedBook.getPublishDate()).isEqualTo(book.getPublishDate());
    }

    @Test
    @DisplayName("존재하는 ISBN으로 조회하면 해당 도서를 반환한다..")
    void findBookByIsbn() {
        //given
        Book book = Book.builder()
                .title("ISBN책 테스트")
                .author("ISBN책 테스트 저자")
                .isbn("1123")
                .price(30000)
                .publishDate(LocalDate.of(2001, 11, 23)).build();
        Book savedBook = bookRepository.save(book);
        String existIsbn= savedBook.getIsbn();
        //when
        Optional<Book> foundBook = bookRepository.findBookByIsbn(existIsbn);

        //then
        assertThat(foundBook)
                .isPresent()
                .get()
                .extracting(Book::getId)
                .isEqualTo(savedBook.getId());
    }
    @Test
    @DisplayName("존재하지 않는 ISBN으로 조회하면 빈 Optional을 반환한다.")
    void findBookByNonExistIsbn() {
        //given
        Book book = Book.builder()
                .title("ISBN책 테스트")
                .author("ISBN책 테스트 저자")
                .isbn("1123")
                .price(30000)
                .publishDate(LocalDate.of(2001, 11, 23)).build();
        Book savedBook = bookRepository.save(book);
        String nonExistIsbn = UUID.randomUUID().toString();
        //when
        Optional<Book> foundBook = bookRepository.findBookByIsbn(nonExistIsbn);

        //then
        assertThat(foundBook).isEmpty();
    }


    @Test
    @DisplayName("존재하는 저자 이름으로 조회하면 해당 저자의 책 List를 반환한다.")
    void findBooksByAuthor() {
        //given
        Book book1 = Book.builder()
                .title("ISBN책 테스트")
                .author("박정호")
                .isbn("1123")
                .price(30000)
                .publishDate(LocalDate.of(2001, 11, 23)).build();

        Book book2 = Book.builder()
                .title("ISBN책 테스트")
                .author("박정호")
                .isbn("1124")
                .price(30000)
                .publishDate(LocalDate.of(2001, 11, 23)).build();

        Book savedbook1 = bookRepository.save(book1);
        Book savedbook2 = bookRepository.save(book2);

        assertThat(savedbook1.getAuthor()).isEqualTo(savedbook2.getAuthor());

        String existAuthor = savedbook1.getAuthor();
        //when
        List<Book> booksByExistAuthor = bookRepository.findBooksByAuthor(existAuthor);
        //then
        assertThat(booksByExistAuthor)
                .isNotEmpty()
                .allMatch(book -> book.getAuthor().equals(existAuthor));




    }

    @Test
    @DisplayName("존재하지 않은 저자 이름으로 조회하면 빈 List 를 반환한다.")
    void findBooksByNonExistAuthor() {
        //given
        Book book1 = Book.builder()
                .title("ISBN책 테스트")
                .author("박정호")
                .isbn("1123")
                .price(30000)
                .publishDate(LocalDate.of(2001, 11, 23)).build();

        Book book2 = Book.builder()
                .title("ISBN책 테스트")
                .author("박정호")
                .isbn("1124")
                .price(30000)
                .publishDate(LocalDate.of(2001, 11, 23)).build();

        Book savedbook1 = bookRepository.save(book1);
        Book savedbook2 = bookRepository.save(book2);

        assertThat(savedbook1.getAuthor()).isEqualTo(savedbook2.getAuthor());

        String nonExistAuthor = UUID.randomUUID().toString();
        //when
        List<Book> booksByNonExistAuthor = bookRepository.findBooksByAuthor(nonExistAuthor);
        //then
        assertThat(booksByNonExistAuthor)
                .isEmpty();
    }

    @Test
    @DisplayName("도서 제목을 수정하면 DB에 변경 사항이 반영된다")
    void updateBook() {
        // given
        Book book = Book.builder()
                .title("수정 전 제목")
                .author("김철수")
                .isbn("1123")
                .price(30000)
                .publishDate(LocalDate.of(2025, 11, 23))
                .build();

        Book savedBook = bookRepository.saveAndFlush(book);

        Long id = savedBook.getId();
        String expectedTitle = "수정 후 제목";

        // when
        savedBook.setTitle(expectedTitle);

        entityManager.flush();
        entityManager.clear();

        // then
        Optional<Book> updatedBook = bookRepository.findById(id);

        assertThat(updatedBook)
                .get()
                .extracting(Book::getTitle)
                .isEqualTo(expectedTitle);
    }

    @Test
    void deleteBook() {
        Book book = Book.builder()
                .title("삭제 할 책")
                .author("삭제할 책 저자")
                .isbn("1234")
                .price(123)
                .publishDate(LocalDate.of(2025, 11, 23)).build();
        Book savedBook = bookRepository.save(book);
        Long id = savedBook.getId();
        bookRepository.deleteById(id);


        assertFalse(bookRepository.existsById(id));
    }
}