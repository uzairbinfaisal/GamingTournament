package com.tournament.manager.models;

import java.io.Serializable;

public abstract class Player implements Serializable {

    private static final long serialVersionUID = 1L;

    protected String name;

    public Player(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public abstract String getDetails();

    @Override
    public String toString() {
        return name;
    }
}