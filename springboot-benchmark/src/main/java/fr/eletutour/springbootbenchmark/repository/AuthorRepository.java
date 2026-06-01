package fr.eletutour.springbootbenchmark.repository;

import fr.eletutour.springbootbenchmark.model.Author;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthorRepository
        extends JpaRepository<Author, Long> {
}