package com.example.demo.service;

import com.example.demo.entity.Category;
import com.example.demo.enums.Role;
import com.example.demo.exception.ApiException;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.security.AccessControl;
import com.example.demo.dto.category.CategoryRequest;
import com.example.demo.dto.category.CategoryResponse;
import com.example.demo.dto.category.UpdateCategoryRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final AccessControl access;

    public CategoryService(CategoryRepository categoryRepository,AccessControl access){
        this.categoryRepository=categoryRepository;
        this.access=access;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> list(long workspaceId,boolean includeInactive){
        access.require(workspaceId);
        return categoryRepository.list(workspaceId,includeInactive).stream().map(this::buildResponse).toList();
    }

    @Transactional
    public CategoryResponse create(long workspaceId,CategoryRequest request){
        access.require(workspaceId,Role.OWNER,Role.ADMIN);
        Category category = new Category(workspaceId,request.name(),request.color(),request.description());
        return buildResponse(categoryRepository.saveAndFlush(category));
    }

    @Transactional
    public CategoryResponse update(long workspaceId,long id,UpdateCategoryRequest request){
        access.require(workspaceId,Role.OWNER,Role.ADMIN);
        Category category = categoryRepository.findLockedByWorkspaceIdAndId(workspaceId,id).orElseThrow(this::missing);
        category.update(request.name(),request.color(),request.description(),request.active());
        return buildResponse(categoryRepository.saveAndFlush(category));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void delete(long workspaceId,long id){
        access.require(workspaceId,Role.OWNER,Role.ADMIN);
        Category category = categoryRepository.findLockedByWorkspaceIdAndId(workspaceId,id).orElseThrow(this::missing);
        if(categoryRepository.hasTickets(workspaceId,id)){
            throw new ApiException(HttpStatus.CONFLICT,"CATEGORY_IN_USE","Tickets use this category. You can deactivate it instead.");
        }
        categoryRepository.delete(category);
    }

    public Category requireActive(long workspaceId,long id){
        Category category = categoryRepository.findByWorkspaceIdAndId(workspaceId,id).orElseThrow(this::missing);
        if(!category.isActive()){
            throw new ApiException(HttpStatus.BAD_REQUEST,"CATEGORY_INACTIVE","Choose an active category.",
                    Map.of("categoryId","This category is inactive."));
        }
        return category;
    }

    private CategoryResponse buildResponse(Category category){
        return new CategoryResponse(category.getId(),category.getName(),category.getColor(),category.getDescription(),category.isActive());
    }

    private ApiException missing(){
        return new ApiException(HttpStatus.NOT_FOUND,"CATEGORY_NOT_FOUND","Category not found.");
    }
}
