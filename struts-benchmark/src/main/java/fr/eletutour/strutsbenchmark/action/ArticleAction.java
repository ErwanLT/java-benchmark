package fr.eletutour.strutsbenchmark.action;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import fr.eletutour.strutsbenchmark.model.Article;
import fr.eletutour.strutsbenchmark.service.ArticleService;
import org.apache.struts2.ServletActionContext;

import java.io.IOException;

public class ArticleAction {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    private final ArticleService service = new ArticleService();

    private Long id;
    private Object result;

    public String execute() throws IOException {
        if ("POST".equalsIgnoreCase(ServletActionContext.getRequest().getMethod())) {
            return create();
        }

        result = service.findAll();
        return "success";
    }

    public String show() {
        result = service.findById(id);
        return "success";
    }

    private String create() throws IOException {
        Article article = OBJECT_MAPPER.readValue(ServletActionContext.getRequest().getInputStream(), Article.class);
        result = service.save(article);
        return "success";
    }

    public Object getResult() {
        return result;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
