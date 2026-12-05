package com.inspirecamp7.myspringboot4lab.book.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.inspirecamp7.myspringboot4lab.book.entity.Book;

public interface BookRepository extends JpaRepository<Book, Long> {
	Optional<Book> findById(Long id);

	Optional<Book> findByIsbn(String isbn);

	@Query("select b from Book b LEFT join fetch b.bookDetail where b.id=:id")
	Optional<Book> findByIdWithBookDetail(@Param("id") Long id);

	@Query("select b from Book b LEFT join fetch b.bookDetail where b.isbn=:isbn")
	Optional<Book> findByIsbnWithBookDetail(@Param("isbn") String isbn);

	@Query("select b from Book b LEFT join fetch b.bookDetail where b.author=:author")
	List<Book> findBooksByAuthor(@Param("author") String author);

	@Query("select b from Book b LEFT join fetch b.bookDetail where b.title=:title")
	List<Book> findBookByTitle(@Param("title") String title);

	// 고민 책 제목으로 검색이면
	boolean existsByIsbn(String isbn);

	//책을 ID, ISBN, 저자, 제목 등으로 검색하는 메서드를 제공합니다.
	// findByIdWithBookDetail과 findByIsbnWithBookDetail 메서드로 Book과 BookDetail을 함께 로드합니다.
	// 중복 ISBN 확인을 위한 existsByIsbn 메서드를 제공합니다.
}
