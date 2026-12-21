package com.example.demo.repository;

import com.example.demo.entity.WorkSpace;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WorkSpaceRepository extends JpaRepository<WorkSpace,Long> {
    boolean existsBySlug(String slug);
}
