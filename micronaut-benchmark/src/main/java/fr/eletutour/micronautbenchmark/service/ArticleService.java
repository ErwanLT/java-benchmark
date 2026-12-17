package fr.eletutour.micronautbenchmark.service;

import fr.eletutour.micronautbenchmark.model.Article;
import fr.eletutour.micronautbenchmark.repository.ArticleRepository;
import jakarta.inject.Singleton;

import java.util.List;

@Singleton
public class ArticleService {

    private final ArticleRepository repository;

    public ArticleService(ArticleRepository repository) {
        this.repository = repository;
    }

    public List<Article> findAll() {
        return repository.findAll();
    }

    public Article findById(Long id) {
        return repository.findById(id).orElseThrow();
    }

    public List<Article> findByAuthor(Long authorId) {
        return repository.findByAuthorId(authorId);
    }

    public Article save(Article article) {
        return repository.save(article);
    }
}
