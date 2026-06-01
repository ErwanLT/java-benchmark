package fr.eletutour.resource;

import fr.eletutour.model.Article;
import fr.eletutour.service.ArticleService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

@Path("/articles")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@ApplicationScoped
public class ArticleResource {

    @Inject
    ArticleService service;

    @GET
    public List<Article> findAll() {
        return service.findAll();
    }

    @GET
    @Path("/{id}")
    public Article findById(@PathParam("id") Long id) {
        return service.findById(id);
    }

    @POST
    public Article create(Article article) {
        return service.save(article);
    }
}
