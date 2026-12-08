package com.inspirecamp7.myspringboot4lab.book;

import java.time.LocalDate;

import com.inspirecamp7.myspringboot4lab.book.entity.Book;
import com.inspirecamp7.myspringboot4lab.book.entity.BookDetail;
import com.inspirecamp7.myspringboot4lab.book.entity.Publisher;

public final class BookTestFixtures {

	private BookTestFixtures() {
	}

	public static Publisher publisher(String name) {
		return new Publisher(name, LocalDate.of(2000, 1, 1), "서울");
	}

	public static Book book(Publisher publisher, String title, String author, String isbn) {
		Book book = Book.builder()
			.title(title)
			.author(author)
			.isbn(isbn)
			.price(10000)
			.publishDate(LocalDate.of(2020, 1, 1))
			.build();
		book.connectPublisher(publisher);
		return book;
	}

	public static BookDetail detail() {
		return BookDetail.builder()
			.description("도서 소개")
			.language("한국어")
			.pageCount(320)
			.publisher("상세정보 표기 출판사")
			.coverImageUrl("https://example.com/cover.jpg")
			.edition("1판")
			.build();
	}
}
