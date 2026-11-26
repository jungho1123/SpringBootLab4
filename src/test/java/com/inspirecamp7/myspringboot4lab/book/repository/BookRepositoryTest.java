package com.inspirecamp7.myspringboot4lab.book.repository;

import com.inspirecamp7.myspringboot4lab.book.entity.Book;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Profile;

import java.time.LocalDate;

import static org.hibernate.validator.internal.util.Contracts.assertNotNull;

@DataJpaTest
@Profile(value = "test")
public class BookRepositoryTest {
    private final BookRepository bookRepository;
    private Book book;
    @Autowired
    public BookRepositoryTest(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @BeforeEach
    void setUp() {
        book = Book.builder()
                .title("스프링 부트 입문")
                .author("박정호")
                .isbn("9788956746425")
                .price(300000)
                .publishDate(LocalDate.of(20001, 11, 23))
                .build();
    }
    @Test
    public void testCreateBook(){
        Book saveBook = bookRepository.save(book);
        assertNotNull(saveBook.getId());
    }
    @Test
    public void testFindBookByIsbn(){}
    @Test
    public void testFindBookByAuthor(){}
    @Test
    public void testUpdateBook(){}
    @Test
    public void testDeleteBook(){}
}
