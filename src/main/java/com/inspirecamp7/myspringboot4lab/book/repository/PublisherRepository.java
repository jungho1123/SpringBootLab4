package com.inspirecamp7.myspringboot4lab.book.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.inspirecamp7.myspringboot4lab.book.entity.Publisher;

@Repository
public interface PublisherRepository extends JpaRepository<Publisher, Long> {

	// 	//출판사 이름으로 특정 출판사를 조회합니다.
	Optional<Publisher> findByName(String name);

	// ID로 출판사를 조회하면서 해당 출판사의 모든 도서를 즉시 로딩합니다. (Fetch Join)
	@Query("select p from Publisher p left join fetch p.books where p.id = :id")
	Optional<Publisher> findByIdWithBooks(@Param("id") Long id);

	// 특정 이름의 출판사가 존재하는지 확인합니다.
	boolean existsByName(String name);

	boolean existsById(Long id);

	@Query("select p from Publisher p where p.id=:id")
	Optional<Publisher> findById(@Param("id") Long id);

}
