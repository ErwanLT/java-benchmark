package fr.eletutour.strutsbenchmark.action;

import fr.eletutour.strutsbenchmark.service.ArticleService;
import fr.eletutour.strutsbenchmark.service.AuthorService;

public class AuthorAction {

    private final AuthorService authorService = new AuthorService();
    private final ArticleService articleService = new ArticleService();

    private Long id;
    private Object result;

    public String execute() {
        result = authorService.findAll();
        return "success";
    }

    public String show() {
        result = authorService.findById(id);
        return "success";
    }

    public String articles() {
        result = articleService.findByAuthor(id);
        return "success";
    }

    public Object getResult() {
        return result;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
