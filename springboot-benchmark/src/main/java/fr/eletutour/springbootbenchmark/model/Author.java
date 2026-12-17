package fr.eletutour.springbootbenchmark.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "authors")
public class Author {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String firstname;

    private String lastname;

    @Column(length = 1000)
    private String bio;

    // Sans cela, article -> auteur -> articles -> auteur... boucle jusqu'à l'exception de Jackson.
    @JsonIgnore
    @OneToMany(mappedBy = "author")
    private List<Article> articles;

    public Author() {
    }

    public Author(String firstname, String lastname, String bio) {
        this.firstname = firstname;
        this.lastname = lastname;
        this.bio = bio;
    }

    public Long getId() {
        return id;
    }

    public String getFirstname() {
        return firstname;
    }

    public void setFirstname(String firstname) {
        this.firstname = firstname;
    }

    public String getLastname() {
        return lastname;
    }

    public void setLastname(String lastname) {
        this.lastname = lastname;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public List<Article> getArticles() {
        return articles;
    }
}