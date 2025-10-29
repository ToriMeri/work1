package com.example.mainservice.repository;

import com.example.mainservice.entity.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, Long> {
    List<Lesson> findByChapterId(Long chapterId);
    Optional<Lesson> findByIdAndChapterId(Long id, Long chapterId);
    boolean existsByChapterIdAndTitle(Long chapterId, String title);
}