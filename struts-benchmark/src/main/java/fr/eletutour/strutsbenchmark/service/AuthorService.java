package fr.eletutour.strutsbenchmark.service;

import fr.eletutour.strutsbenchmark.model.Author;
import fr.eletutour.strutsbenchmark.repository.AuthorRepository;

import java.util.List;

public class AuthorService {

    private final AuthorRepository repository;

    public AuthorService() {
        this(new AuthorRepository());
    }

    AuthorService(AuthorRepository repository) {
        this.repository = repository;
    }

    public List<Author> findAll() {
        return repository.findAll();
    }

    public Author findById(Long id) {
        return repository.findById(id)
                .orElseThrow();
    }
}
