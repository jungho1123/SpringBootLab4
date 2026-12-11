package com.inspirecamp7.myspringboot4lab.book.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.inspirecamp7.myspringboot4lab.book.dto.request.PublisherCreateRequest;
import com.inspirecamp7.myspringboot4lab.book.dto.request.PublisherUpdateRequest;
import com.inspirecamp7.myspringboot4lab.book.dto.response.book.BookResponse;
import com.inspirecamp7.myspringboot4lab.book.dto.response.publisher.PublisherResponse;
import com.inspirecamp7.myspringboot4lab.book.dto.response.publisher.PublisherSummaryResponse;
import com.inspirecamp7.myspringboot4lab.book.entity.Publisher;
import com.inspirecamp7.myspringboot4lab.book.global.exception.code.ErrorCode;
import com.inspirecamp7.myspringboot4lab.book.global.exception.custom.BusinessException;
import com.inspirecamp7.myspringboot4lab.book.repository.BookDetailRepository;
import com.inspirecamp7.myspringboot4lab.book.repository.BookRepository;
import com.inspirecamp7.myspringboot4lab.book.repository.PublisherRepository;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class PublisherService {
	private final PublisherRepository publisherRepository;
	private final BookRepository bookRepository;
	private final BookDetailRepository bookDetailRepository;

	//ID로 특정 출판사를 조회하며, 해당 출판사의 모든 도서 정보를 포함합니다.
	public PublisherResponse getPublisherById(Long id) {
		Publisher publisher = publisherRepository.findById(id)
			.orElseThrow(() -> new BusinessException(ErrorCode.PUBLISHER_NOT_FOUND_BY_ID));
		return toPublisherResponse(publisher);
	}

	public PublisherResponse getPublisherByName(String name) {
		Publisher publisher = publisherRepository.findByName(name)
			.orElseThrow(() -> new BusinessException(ErrorCode.PUBLISHER_NOT_FOUND_BY_NAME));
		return toPublisherResponse(publisher);
	}

	@Transactional
	public PublisherResponse createPublisher(PublisherCreateRequest request) {
		if (publisherRepository.existsByName(request.name())) {
			throw new BusinessException(ErrorCode.PUBLISHER_DUPLICATE_NAME);
		}
		Publisher publisher = Publisher.builder()
			.name(request.name())
			.establishedDate(request.establishedDate())
			.address(request.address())
			.build();
		publisherRepository.save(publisher);
		return PublisherResponse.fromEntity(publisher, List.of());
	}

	//모든 출판사를 조회하며, 각 출판사의 도서 수를 포함합니다.
	public List<PublisherSummaryResponse> findAllPublishers() {
		return publisherRepository.findAllSummaries();
	}

	public List<BookResponse> findBooksByPublisherId(Long publisherId) {
		if (!publisherRepository.existsById(publisherId)) {
			throw new BusinessException(ErrorCode.PUBLISHER_NOT_FOUND_BY_ID);
		}
		return bookRepository.findByPublisherId(publisherId)
			.stream()
			.map(BookResponse::fromEntity)
			.toList();
	}

	public void deletePublisher(@Valid Long id) {
		Publisher publisher = publisherRepository.findById(id)
			.orElseThrow(() -> new BusinessException(ErrorCode.PUBLISHER_NOT_FOUND_BY_ID));

		if (bookRepository.countByPublisherId(id) > 0) {
			throw new BusinessException(ErrorCode.PUBLISHER_CAN_NOT_DELETE);
		}
		publisherRepository.delete(publisher);

	}

	private PublisherResponse toPublisherResponse(Publisher publisher) {
		return PublisherResponse.fromEntity(publisher, bookRepository.findSummariesByPublisherId(publisher.getId()));
	}

	@Transactional
	public PublisherResponse updatePublisher(Long id, PublisherUpdateRequest request) {
		Publisher publisher = publisherRepository.findById(id)
			.orElseThrow(() -> new BusinessException(ErrorCode.PUBLISHER_NOT_FOUND_BY_ID));
		// 잠시만 출판사 이름 바꾸면 기존에 있는 책들 디테일에 있는 name도 업데이트 해줘야하네

		if (request.name() != null) {
			validateName(id, request.name());
			bookDetailRepository.findByPublisher(publisher.getName())
				.forEach(bookDetail -> bookDetail.updatePublisher(request.name()));
		}

		publisher.update(request.name(), request.establishedDate(), request.address());
		return toPublisherResponse(publisher);
	}

	private void validateName(Long id, String name) {
		if (name == null) {
			return;
		}

		if (publisherRepository.existsByNameAndIdNot(name, id)) {
			throw new BusinessException(
				ErrorCode.PUBLISHER_DUPLICATE_NAME);
		}
	}

	//이름으로 특정 출판사를 조회합니다.
	//새로운 출판사를 생성합니다. 이름 중복을 검증합니다

	//기존 출판사 정보를 수정합니다. 이름 중복(자신 제외)을 검증합니다.

	//출판사를 삭제합니다. 해당 출판사에 도서가 있는 경우 삭제를 거부합니다.
}
