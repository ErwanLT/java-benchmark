package fr.eletutour.service;

import fr.eletutour.model.Author;
import fr.eletutour.repository.AuthorRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;

@ApplicationScoped
public class AuthorService {

    @Inject
    AuthorRepository repository;

    public List<Author> findAll() {
        return repository.listAll();
    }

    public Author findById(Long id) {
        return repository.findByIdOptional(id)
                .orElseThrow();
    }
}
