package com.example.demo.entity;

import jakarta.persistence.*;

@Entity
@Table(name="categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "workspace_id")
    private long workspaceId;

    private String name;

    private String color;

    private String description;

    private boolean active = true;

    public Category(){}

    public Category(long workspaceId,String name,String color,String description){
        this.workspaceId=workspaceId;
        update(name,color,description,true);
    }

    public void update(String name,String color,String description,Boolean active){
        if(name!=null) this.name = name.strip();
        if(color!=null) this.color = color;
        if(description!=null) this.description = description.isBlank() ? null : description.strip();
        if(active!=null) this.active = active;
    }

    public Long getId() {
        return id;
    }

    public long getWorkspaceId() {
        return workspaceId;
    }

    public String getName() {
        return name;
    }

    public String getColor() {
        return color;
    }

    public String getDescription() {
        return description;
    }

    public boolean isActive() {
        return active;
    }
}
