package com.inspirecamp7.myspringboot4lab.book.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.inspirecamp7.myspringboot4lab.book.entity.BookDetail;

public interface BookDetailRepository extends JpaRepository<BookDetail, Long> {
	//findByBookId로 특정 책의 상세 정보를 조회합니다.
	// findByIdWithBook로 상세 정보와 함께 책 정보를 로드합니다.
	// findByPublisher로 특정 출판사의 책 상세 정보를 조회합니다.

}
