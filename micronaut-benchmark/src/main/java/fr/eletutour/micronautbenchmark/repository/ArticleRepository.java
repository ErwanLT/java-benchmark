package fr.eletutour.micronautbenchmark.repository;

import fr.eletutour.micronautbenchmark.model.Article;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.jpa.repository.JpaRepository;

import java.util.List;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {

    // Requête JPQL générée à la compilation : from Article where author.id = :authorId
    List<Article> findByAuthorId(Long authorId);
}
