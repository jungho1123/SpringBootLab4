package com.inspirecamp7.myspringboot4lab.book.entity;

import java.time.LocalDate;
import java.util.Objects;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Table(name = "books")
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Book {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "book_id")
	private Long id;
	@Column(nullable = false)
	private String title;
	@Column(nullable = false)
	private String author;
	@Column(nullable = false, unique = true)
	private String isbn;

	@Column(nullable = false)
	@PositiveOrZero
	private Integer price;

	@Column(nullable = false)
	@PastOrPresent
	private LocalDate publishDate;

	@OneToOne(fetch = FetchType.LAZY,
		mappedBy = "book", cascade = CascadeType.ALL)
	private BookDetail bookDetail;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "publisher_id", nullable = false)
	private Publisher publisher;

	@SuppressWarnings("checkstyle:RegexpMultiline")
	@Builder
	public Book(String title, String author, String isbn, Integer price, LocalDate publishDate) {
		this.title = title;
		this.author = author;
		this.isbn = isbn;
		this.price = price;
		this.publishDate = publishDate;
	}

	public void update(
		String title,
		String author,
		String isbn,
		Integer price,
		LocalDate publishDate
	) {
		this.title = Objects.requireNonNullElse(title, this.title);
		this.author = Objects.requireNonNullElse(author, this.author);
		this.isbn = Objects.requireNonNullElse(isbn, this.isbn);
		this.price = Objects.requireNonNullElse(price, this.price);
		this.publishDate = Objects.requireNonNullElse(
			publishDate, this.publishDate
		);
	}

	// TODO 1. mappedBy와 @JoinColumn을 비교해 연관관계의 주인이 어느 쪽인지 찾아보자.
	// TODO 2. 새 BookDetail을 처음 연결할 때 두 객체가 각각 무엇을 참조해야 하는지 생각해 보자.
	// TODO 3. 메서드를 한 번 호출한 뒤 양쪽 getter로 처음 만든 두 객체가 서로를 가리키는지 확인해 보자.
	public void assignBookDetail(BookDetail bookDetail) {
		this.bookDetail = bookDetail;
		bookDetail.linkBook(this);
	}


	public void connectPublisher(Publisher publisher) {
		Objects.requireNonNull(publisher);
		if (this.publisher == publisher) {
			return;
		}
		if (this.publisher != null) {
			this.publisher.removeBook(this);
		}
		//새로운 출판사 연결
		this.publisher = publisher;

		publisher.addBook(this);
	}

}
