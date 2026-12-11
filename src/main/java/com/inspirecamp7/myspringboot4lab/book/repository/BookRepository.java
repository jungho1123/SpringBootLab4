package com.inspirecamp7.myspringboot4lab.book.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.inspirecamp7.myspringboot4lab.book.dto.response.book.BookSimpleResponse;
import com.inspirecamp7.myspringboot4lab.book.entity.Book;
import com.inspirecamp7.myspringboot4lab.book.projection.PublisherBookCount;

@Repository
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

	/// new
	//작가명에 특정 문자열이 포함된 도서를 대소문자 구분 없이 검색합니다.
	@Query("select b from Book b left join fetch b.bookDetail  join fetch b.publisher where lower(b.author) like "
		+ "lower(concat('%', :author, '%') )")
	List<Book> findByAuthorContainingIgnoreCase(String author);

	//제목에 특정 문자열이 포함된 도서를 대소문자 구분 없이 검색합니다.
	@Query("select b from Book b left join fetch b.bookDetail  join fetch b.publisher where lower(b.title) like "
		+ "lower(concat('%', :title, '%') )")
	List<Book> findByTitleContainingIgnoreCase(String title);
	//ID로 도서를 조회하면서 BookDetail을 즉시 로딩합니다. (Fetch Join) 위에 이미 있음

	//ID로 도서를 조회하면서 BookDetail과 Publisher를 모두 즉시 로딩합니다.
	@Query("select b from Book b left join  fetch b.bookDetail join fetch b.publisher where b.id=:id")
	Optional<Book> findByIdWithAllDetails(@Param("id") Long id);

	//ISBN으로 도서를 조회하면서 BookDetail을 즉시 로딩합니다. 이미 위에 있음

	@Query("select b from Book b join fetch b.publisher left join fetch b.bookDetail")
	List<Book> findAllWithDetails();

	@Query("""
		select b from Book b join fetch b.publisher left join fetch b.bookDetail
		where b.publisher.id = :publisherId
		""")
	List<Book> findByPublisherId(@Param("publisherId") Long publisherId);

	@Query("""
		select b.id, b.title, b.author, b.isbn from Book b
		where b.publisher.id = :publisherId
		""")
	List<BookSimpleResponse> findSummariesByPublisherId(@Param("publisherId") Long publisherId);

	@Query("""
		select b.publisher.id as publisherId, count(b) as bookCount
		from Book b group by b.publisher.id
		""")
	List<PublisherBookCount> countBooksByPublisher();

	//countByPublisherId(Long publisherId)  특정 출판사의 도서 수를 계산합니다.
	@Query(" SELECT COUNT(b) FROM Book b WHERE b.publisher.id = :publisherId")
	Long countByPublisherId(@Param("publisherId") Long publisherId);

	boolean existsByIsbnAndIdNot(String isbn, Long id);

}
