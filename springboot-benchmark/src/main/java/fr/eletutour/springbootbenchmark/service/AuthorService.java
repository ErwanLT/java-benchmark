package fr.eletutour.springbootbenchmark.service;

import fr.eletutour.springbootbenchmark.model.Author;
import fr.eletutour.springbootbenchmark.repository.AuthorRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthorService {

    private final AuthorRepository repository;

    public AuthorService(AuthorRepository repository) {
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