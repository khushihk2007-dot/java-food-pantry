package com.smartpantry.backend.model;

import java.util.List;

/**
 * Represents a predefined recipe with required ingredients and instructions.
 */
public class Recipe {

    private Long id;
    private String name;
    private String description;
    private List<String> requiredIngredients;
    private List<String> instructions;

    public Recipe() {
    }

    public Recipe(Long id, String name, String description,
                  List<String> requiredIngredients, List<String> instructions) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.requiredIngredients = requiredIngredients;
        this.instructions = instructions;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getRequiredIngredients() {
        return requiredIngredients;
    }

    public void setRequiredIngredients(List<String> requiredIngredients) {
        this.requiredIngredients = requiredIngredients;
    }

    public List<String> getInstructions() {
        return instructions;
    }

    public void setInstructions(List<String> instructions) {
        this.instructions = instructions;
    }
}
