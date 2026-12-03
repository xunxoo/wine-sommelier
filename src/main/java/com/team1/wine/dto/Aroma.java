package com.team1.wine.dto;

public class Aroma {

    private final Long id;
    private final String name;
    private final String category;

    public Aroma(Long id, String name, String category) {
        this.id = id;
        this.name = name;
        this.category = category;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }
}
