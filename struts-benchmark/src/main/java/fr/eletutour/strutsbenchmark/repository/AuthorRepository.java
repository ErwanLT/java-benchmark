package fr.eletutour.strutsbenchmark.repository;

import fr.eletutour.strutsbenchmark.config.Jpa;
import fr.eletutour.strutsbenchmark.model.Author;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

public class AuthorRepository {

    public List<Author> findAll() {
        try (EntityManager entityManager = Jpa.entityManager()) {
            return entityManager.createQuery("select author from Author author", Author.class)
                    .getResultList();
        }
    }

    public Optional<Author> findById(Long id) {
        try (EntityManager entityManager = Jpa.entityManager()) {
            return Optional.ofNullable(entityManager.find(Author.class, id));
        }
    }
}
