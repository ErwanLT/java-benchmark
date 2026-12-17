package fr.eletutour.micronautbenchmark.controller;

import fr.eletutour.micronautbenchmark.model.Article;
import fr.eletutour.micronautbenchmark.service.ArticleService;
import io.micronaut.http.annotation.*;
import io.micronaut.scheduling.TaskExecutors;
import io.micronaut.scheduling.annotation.ExecuteOn;

import java.util.List;

@Controller("/articles")
@ExecuteOn(TaskExecutors.BLOCKING)
public class ArticleController {

    private final ArticleService service;

    public ArticleController(ArticleService service) {
        this.service = service;
    }

    @Get
    public List<Article> findAll() {
        return service.findAll();
    }

    @Get("/{id}")
    public Article findById(Long id) {
        return service.findById(id);
    }

    @Post
    public Article create(@Body Article article) {
        return service.save(article);
    }
}
