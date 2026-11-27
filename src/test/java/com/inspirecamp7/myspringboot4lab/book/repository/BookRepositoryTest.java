package com.inspirecamp7.myspringboot4lab.book.repository;

import com.inspirecamp7.myspringboot4lab.book.entity.Book;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("dev")
@Transactional
class BookRepositoryTest {
    private final BookRepository bookRepository;

    @Autowired
    public BookRepositoryTest(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Test
    void createBook() {
        Book book = Book.builder()
                .title("도서추가")
                .author("박정호")
                .isbn("1123")
                .price(30000)
                .publishDate(LocalDate.of(2001, 11, 23)).build();
        assertNotNull(book);
        Book savedBook = bookRepository.save(book);
        assertNotNull(savedBook.getId());
        assertTrue(bookRepository.existsById(savedBook.getId()));
    }

    @Test
    void findBookByIsbn() {
        String targetIsbn = "9788956746425";
        Optional<Book> book = bookRepository.findBookByIsbn(targetIsbn);
        assertTrue(book.isPresent());
        assertEquals(targetIsbn, book.get().getIsbn());
    }

    @Test
    void findBooksByAuthor() {
        String targetAuthor = "홍길동";
        List<Book> books = bookRepository.findBooksByAuthor(targetAuthor);
        assertFalse(books.isEmpty());
        assertTrue(books.stream().allMatch(book -> book.getAuthor().equals(targetAuthor)));

    }

    @Test
    void updateBook() {
        Book book = Book.builder()
                .title("수정 전 제목")
                .author("김철수")
                .isbn("1123")
                .price(30000)
                .publishDate(LocalDate.of(2025, 11, 23))
                .build();
        Book savedBook = bookRepository.save(book);
        Long id = savedBook.getId();

        Book updateBook = Book.builder()
                .title("수정 후 제목")
                .author("박정호")
                .isbn("20011123")
                .price(2000)
                .publishDate(LocalDate.of(2001, 11, 23)).build();
        Book target = bookRepository.findById(id).orElseThrow();
        target.update(updateBook);
        bookRepository.flush();

        Book updatedBook = bookRepository.findById(id).orElseThrow();

        assertEquals(id, updatedBook.getId());
        assertThat(updatedBook)
                .usingRecursiveComparison()
                .ignoringFields("id")
                .isEqualTo(updateBook);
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