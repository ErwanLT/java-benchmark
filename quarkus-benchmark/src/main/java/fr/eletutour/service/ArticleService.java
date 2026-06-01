package fr.eletutour.service;

import fr.eletutour.model.Article;
import fr.eletutour.repository.ArticleRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;

@ApplicationScoped
public class ArticleService {

    @Inject
    ArticleRepository repository;

    public List<Article> findAll() {
        return repository.listAll();
    }

    public Article findById(Long id) {
        return repository.findByIdOptional(id)
                .orElseThrow();
    }

    public List<Article> findByAuthor(Long authorId) {
        return repository.findByAuthorId(authorId);
    }

    @Transactional
    public Article save(Article article) {
        repository.persist(article);
        return article;
    }
}
