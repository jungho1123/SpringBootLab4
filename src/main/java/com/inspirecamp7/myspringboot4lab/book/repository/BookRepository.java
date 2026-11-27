package com.inspirecamp7.myspringboot4lab.book.repository;

import com.inspirecamp7.myspringboot4lab.book.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book,Long> {
    Optional<Book> findBookByIsbn(String isbn);
    List<Book> findBooksByAuthor(String author);
    Optional<Book> updateBook(Book book);
}
