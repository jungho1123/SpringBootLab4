package com.inspirecamp7.myspringboot4lab.book.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.inspirecamp7.myspringboot4lab.book.dto.response.PublisherResponse;
import com.inspirecamp7.myspringboot4lab.book.dto.response.PublisherSimpleResponse;
import com.inspirecamp7.myspringboot4lab.book.entity.Publisher;
import com.inspirecamp7.myspringboot4lab.book.global.exception.code.ErrorCode;
import com.inspirecamp7.myspringboot4lab.book.global.exception.custom.BusinessException;
import com.inspirecamp7.myspringboot4lab.book.repository.BookRepository;
import com.inspirecamp7.myspringboot4lab.book.repository.PublisherRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class PublisherService {
	private final PublisherRepository publisherRepository;
	private final BookRepository bookRepository;

	//모든 출판사를 조회하며, 각 출판사의 도서 수를 포함합니다.
	public List<PublisherSimpleResponse> findAllPublishers() {
		return publisherRepository.findAll().stream()
			.map(publisher -> PublisherSimpleResponse.fromEntity(
				publisher, bookRepository.countByPublisherId(publisher.getId())))
			.toList();
	}

	//ID로 특정 출판사를 조회하며, 해당 출판사의 모든 도서 정보를 포함합니다.
	public PublisherResponse getPublisherById(Long id) {
		Publisher publisher = publisherRepository.findByIdWithBooks(id)
			.orElseThrow(() -> new BusinessException(ErrorCode.PUBLISHER_NOT_FOUND_BY_ID));
		Long bookCount = bookRepository.countByPublisherId(publisher.getId());
		return PublisherResponse.fromEntity(publisher, bookCount);
	}

	//이름으로 특정 출판사를 조회합니다.
	//새로운 출판사를 생성합니다. 이름 중복을 검증합니다

	//기존 출판사 정보를 수정합니다. 이름 중복(자신 제외)을 검증합니다.

	//출판사를 삭제합니다. 해당 출판사에 도서가 있는 경우 삭제를 거부합니다.
}
