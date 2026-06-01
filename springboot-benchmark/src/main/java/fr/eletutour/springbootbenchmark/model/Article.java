package fr.eletutour.springbootbenchmark.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "articles")
public class Article {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    private String slug;

    @Column(length = 4000)
    private String content;

    private LocalDateTime publishedAt;

    @ManyToOne
    @JoinColumn(name = "author_id")
    private Author author;

    public Article() {
    }

    public Article(
            String title,
            String slug,
            String content,
            LocalDateTime publishedAt,
            Author author
    ) {
        this.title = title;
        this.slug = slug;
        this.content = content;
        this.publishedAt = publishedAt;
        this.author = author;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getSlug() {
        return slug;
    }

    public String getContent() {
        return content;
    }

    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    public Author getAuthor() {
        return author;
    }
}