package fr.eletutour.micronautbenchmark.controller;

import fr.eletutour.micronautbenchmark.model.Article;
import fr.eletutour.micronautbenchmark.model.Author;
import fr.eletutour.micronautbenchmark.service.ArticleService;
import fr.eletutour.micronautbenchmark.service.AuthorService;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.scheduling.TaskExecutors;
import io.micronaut.scheduling.annotation.ExecuteOn;

import java.util.List;

@Controller("/authors")
@ExecuteOn(TaskExecutors.BLOCKING)
public class AuthorController {

    private final AuthorService authorService;
    private final ArticleService articleService;

    public AuthorController(AuthorService authorService, ArticleService articleService) {
        this.authorService = authorService;
        this.articleService = articleService;
    }

    @Get
    public List<Author> findAll() {
        return authorService.findAll();
    }

    @Get("/{id}")
    public Author findById(Long id) {
        return authorService.findById(id);
    }

    @Get("/{id}/articles")
    public List<Article> findArticles(Long id) {
        return articleService.findByAuthor(id);
    }
}
