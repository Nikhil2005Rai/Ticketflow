package com.example.demo.entity;

import jakarta.persistence.*;

@Entity
@Table(name="workspaces")
public class WorkSpace {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String slug;

    private String description;

    public WorkSpace(){}

    public WorkSpace(String name,String slug,String description){
        this.slug=slug;
        update(name,description);
    }

    public void update(String name,String description){
        if(name!=null) this.name = name.strip();
        if(description!=null) this.description = description.isBlank() ? null : description.strip();
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getSlug() {
        return slug;
    }

    public String getDescription() {
        return description;
    }
}
