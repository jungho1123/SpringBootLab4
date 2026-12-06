package com.inspirecamp7.myspringboot4lab.book.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.inspirecamp7.myspringboot4lab.book.entity.BookDetail;

@Repository
public interface BookDetailRepository extends JpaRepository<BookDetail, Long> {
	//findByBookId로 특정 책의 상세 정보를 조회합니다.
	Optional<BookDetail> findByBookId(Long bookId);

	// findByIdWithBook로 상세 정보와 함께 책 정보를 로드합니다.
	@Query("SELECT bd FROM BookDetail bd JOIN FETCH bd.book WHERE bd.id = :id")
	Optional<BookDetail> findByIdWithBook(@Param("id") Long id);

	// findByPublisher로 특정 출판사의 책 상세 정보를 조회합니다.
	List<BookDetail> findByPublisher(String publisher);
}
