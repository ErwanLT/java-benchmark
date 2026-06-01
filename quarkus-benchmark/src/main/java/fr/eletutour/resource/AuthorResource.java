package fr.eletutour.resource;

import fr.eletutour.model.Article;
import fr.eletutour.model.Author;
import fr.eletutour.service.ArticleService;
import fr.eletutour.service.AuthorService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

@Path("/authors")
@Produces(MediaType.APPLICATION_JSON)
@ApplicationScoped
public class AuthorResource {

    @Inject
    AuthorService authorService;

    @Inject
    ArticleService articleService;

    @GET
    public List<Author> findAll() {
        return authorService.findAll();
    }

    @GET
    @Path("/{id}")
    public Author findById(@PathParam("id") Long id) {
        return authorService.findById(id);
    }

    @GET
    @Path("/{id}/articles")
    public List<Article> findArticles(@PathParam("id") Long id) {
        return articleService.findByAuthor(id);
    }
}
