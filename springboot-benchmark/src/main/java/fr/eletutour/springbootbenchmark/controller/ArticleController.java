package fr.eletutour.springbootbenchmark.controller;

import fr.eletutour.springbootbenchmark.model.Article;
import fr.eletutour.springbootbenchmark.service.ArticleService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/articles")
public class ArticleController {

    private final ArticleService service;

    public ArticleController(ArticleService service) {
        this.service = service;
    }

    @GetMapping
    public List<Article> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Article findById(
            @PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public Article create(
            @RequestBody Article article
    ) {
        return service.save(article);
    }
}