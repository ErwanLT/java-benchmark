package fr.eletutour.springbootbenchmark.controller;


import fr.eletutour.springbootbenchmark.model.Author;
import fr.eletutour.springbootbenchmark.service.ArticleService;
import fr.eletutour.springbootbenchmark.service.AuthorService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/authors")
public class AuthorController {

    private final AuthorService authorService;
    private final ArticleService articleService;

    public AuthorController(
            AuthorService authorService,
            ArticleService articleService) {
        this.authorService = authorService;
        this.articleService = articleService;
    }

    @GetMapping
    public List<Author> findAll() {
        return authorService.findAll();
    }

    @GetMapping("/{id}")
    public Author findById(@PathVariable Long id) {
        return authorService.findById(id);
    }

    @GetMapping("/{id}/articles")
    public List<?> findArticles(@PathVariable Long id) {
        return articleService.findByAuthor(id);
    }
}