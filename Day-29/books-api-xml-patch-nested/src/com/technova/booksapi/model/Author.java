package com.technova.booksapi.model;

/**
 * Author entity stored in-memory for nested /authors/{id}/books routes.
 */
public class Author {

    private Long id;
    private String name;
    private String country;

    public Author() {
    }

    public Author(Long id, String name, String country) {
        this.id = id;
        this.name = name;
        this.country = country;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }
}
