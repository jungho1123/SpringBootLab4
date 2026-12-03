package com.inspirecamp7.myspringboot4lab.book.entity;

import java.time.LocalDate;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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
		Integer price,
		LocalDate publishDate
	) {
		this.title = Objects.requireNonNullElse(title, this.title);
		this.author = Objects.requireNonNullElse(author, this.author);
		this.price = Objects.requireNonNullElse(price, this.price);
		this.publishDate = Objects.requireNonNullElse(
			publishDate, this.publishDate
		);
	}

}
