package fr.eletutour.micronautbenchmark.service;

import fr.eletutour.micronautbenchmark.model.Author;
import fr.eletutour.micronautbenchmark.repository.AuthorRepository;
import jakarta.inject.Singleton;

import java.util.List;

@Singleton
public class AuthorService {

    private final AuthorRepository repository;

    public AuthorService(AuthorRepository repository) {
        this.repository = repository;
    }

    public List<Author> findAll() {
        return repository.findAll();
    }

    public Author findById(Long id) {
        return repository.findById(id).orElseThrow();
    }
}
