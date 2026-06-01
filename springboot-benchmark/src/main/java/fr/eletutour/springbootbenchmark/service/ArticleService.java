package fr.eletutour.springbootbenchmark.service;

import fr.eletutour.springbootbenchmark.model.Article;
import fr.eletutour.springbootbenchmark.repository.ArticleRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ArticleService {

    private final ArticleRepository repository;

    public ArticleService(ArticleRepository repository) {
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