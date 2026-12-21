package com.example.demo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.category.CategoryRequest;
import com.example.demo.dto.category.CategoryResponse;
import com.example.demo.dto.category.UpdateCategoryRequest;
import com.example.demo.service.CategoryService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/workspaces/{workspaceId}/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService){
        this.categoryService=categoryService;
    }

    @GetMapping
    public List<CategoryResponse> list(@PathVariable long workspaceId, @RequestParam(defaultValue = "false") boolean includeInactive){
        return categoryService.list(workspaceId,includeInactive);
    }

    @PostMapping
    public ResponseEntity<CategoryResponse> create(@PathVariable long workspaceId,@Valid @RequestBody CategoryRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryService.create(workspaceId,request));
    }

    @PatchMapping("/{id}")
    public CategoryResponse update(@PathVariable long workspaceId,@PathVariable long id,@Valid @RequestBody UpdateCategoryRequest request){
        return categoryService.update(workspaceId,id,request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long workspaceId,@PathVariable long id){
        categoryService.delete(workspaceId,id);
        return ResponseEntity.noContent().build();
    }
}
