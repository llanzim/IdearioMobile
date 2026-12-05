package br.edu.uemg.ideariomobile.model;

import androidx.annotation.NonNull;

import java.io.Serializable;

public class CategoryModel implements Serializable {

    private static final long serialVersionUID = 1L;

    private long id;
    private String name;

    public CategoryModel() {
    }

    public CategoryModel(long id, String name) {
        this.id = id;
        this.name = name;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @NonNull
    @Override
    public String toString() {
        return name != null ? name : "";
    }
}