package com.inspirecamp7.myspringboot4lab.book.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.inspirecamp7.myspringboot4lab.book.entity.Book;

public interface BookRepository extends JpaRepository<Book, Long> {
	Optional<Book> findBookByIsbn(String isbn);

	boolean existsByIsbn(String isbn);

	List<Book> findBooksByAuthor(String author);
}
