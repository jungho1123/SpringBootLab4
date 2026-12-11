package com.inspirecamp7.myspringboot4lab.book.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "book_details")
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class BookDetail {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column
	private String description;

	@Column
	private String language;

	@Column
	private Integer pageCount;

	@Column
	private String coverImageUrl;

	@Column
	private String edition;

	@Column
	private String publisher;

	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "book_id", unique = true)
	private Book book;

	@Builder
	public BookDetail(String description, String language, Integer pageCount, String coverImageUrl, String edition,
		String publisher) {
		this.description = description;
		this.language = language;
		this.pageCount = pageCount;
		this.publisher = publisher;
		this.coverImageUrl = coverImageUrl;
		this.edition = edition;
	}

	public void update(
		String description,
		String language,
		Integer pageCount,
		String publisher,
		String coverImageUrl,
		String edition
	) {
		if (description != null)
			this.description = description;
		if (language != null)
			this.language = language;
		if (pageCount != null)
			this.pageCount = pageCount;
		if (publisher != null)
			this.publisher = publisher;
		if (coverImageUrl != null)
			this.coverImageUrl = coverImageUrl;
		if (edition != null)
			this.edition = edition;
	}

	public void updatePublisher(String publisher) {
		if (publisher != null) {
			this.publisher = publisher;
		}
	}

	void linkBook(Book book) {
		this.book = book;
	}

}
