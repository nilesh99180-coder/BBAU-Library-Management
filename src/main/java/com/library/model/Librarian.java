package com.library.model;

public class Librarian extends Person {

    private String username;

    public Librarian(int id, String name, String email, String username) {
        super(id, name, email);
        this.username = username;
    }

    public String getUsername() {
        return username;
    }

    @Override
    public String getRole() {
        return "Librarian";
    }
}