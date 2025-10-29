package com.example.mainservice.repository;

import com.example.mainservice.entity.Chapter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChapterRepository extends JpaRepository<Chapter, Long> {
    List<Chapter> findByCourseId(Long courseId);
    Optional<Chapter> findByIdAndCourseId(Long id, Long courseId);
    boolean existsByCourseIdAndTitle(Long courseId, String title);
}