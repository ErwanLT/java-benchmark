package fr.eletutour.strutsbenchmark.repository;

import fr.eletutour.strutsbenchmark.config.Jpa;
import fr.eletutour.strutsbenchmark.model.Article;
import fr.eletutour.strutsbenchmark.model.Author;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.util.List;
import java.util.Optional;

public class ArticleRepository {

    public List<Article> findAll() {
        try (EntityManager entityManager = Jpa.entityManager()) {
            return entityManager.createQuery("select article from Article article", Article.class)
                    .getResultList();
        }
    }

    public Optional<Article> findById(Long id) {
        try (EntityManager entityManager = Jpa.entityManager()) {
            return Optional.ofNullable(entityManager.find(Article.class, id));
        }
    }

    public List<Article> findByAuthorId(Long authorId) {
        try (EntityManager entityManager = Jpa.entityManager()) {
            return entityManager.createQuery(
                            "select article from Article article where article.author.id = :authorId",
                            Article.class)
                    .setParameter("authorId", authorId)
                    .getResultList();
        }
    }

    public Article save(Article article) {
        EntityTransaction transaction = null;
        try (EntityManager entityManager = Jpa.entityManager()) {
            transaction = entityManager.getTransaction();
            transaction.begin();
            if (article.getAuthor() != null && article.getAuthor().getId() != null) {
                article.setAuthor(entityManager.find(Author.class, article.getAuthor().getId()));
            }
            Article saved = entityManager.merge(article);
            transaction.commit();
            return saved;
        } catch (RuntimeException exception) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            throw exception;
        }
    }
}
