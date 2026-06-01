package fr.eletutour.strutsbenchmark.service;

import fr.eletutour.strutsbenchmark.model.Article;
import fr.eletutour.strutsbenchmark.repository.ArticleRepository;

import java.util.List;

public class ArticleService {

    private final ArticleRepository repository;

    public ArticleService() {
        this(new ArticleRepository());
    }

    ArticleService(ArticleRepository repository) {
        this.repository = repository;
    }

    public List<Article> findAll() {
        return repository.findAll();
    }

    public Article findById(Long id) {
        return repository.findById(id)
                .orElseThrow();
    }

    public List<Article> findByAuthor(Long authorId) {
        return repository.findByAuthorId(authorId);
    }

    public Article save(Article article) {
        return repository.save(article);
    }
}
