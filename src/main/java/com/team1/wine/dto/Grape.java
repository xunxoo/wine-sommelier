package com.team1.wine.dto;

public class Grape {

    private final Long id;
    private final String name;

    public Grape(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
