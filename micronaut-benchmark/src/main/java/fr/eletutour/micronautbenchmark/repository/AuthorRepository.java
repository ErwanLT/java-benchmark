package fr.eletutour.micronautbenchmark.repository;

import fr.eletutour.micronautbenchmark.model.Author;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.jpa.repository.JpaRepository;

@Repository
public interface AuthorRepository extends JpaRepository<Author, Long> {
}
