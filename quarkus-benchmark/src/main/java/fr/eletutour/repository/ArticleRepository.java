package fr.eletutour.repository;

import fr.eletutour.model.Article;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class ArticleRepository implements PanacheRepository<Article> {

    /**
     * Équivalent de findByAuthorId(Long authorId) dans Spring Data JPA.
     * Panache génère le JPQL : from Article where author.id = :authorId
     */
    public List<Article> findByAuthorId(Long authorId) {
        return find("author.id", authorId).list();
    }
}
