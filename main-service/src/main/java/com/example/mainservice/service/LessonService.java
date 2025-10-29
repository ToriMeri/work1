package com.example.mainservice.service;

import com.example.mainservice.dto.LessonDTO;
import com.example.mainservice.entity.Chapter;
import com.example.mainservice.entity.Lesson;
import com.example.mainservice.exception.ResourceNotFoundException;
import com.example.mainservice.repository.ChapterRepository;
import com.example.mainservice.repository.LessonRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LessonService {

    private final LessonRepository lessonRepository;
    private final ChapterRepository chapterRepository;

    @Transactional(readOnly = true)
    public List<LessonDTO> getLessonsByChapterId(Long chapterId, Long courseId) {
        log.info("Fetching lessons for chapter id: {} in course id: {}", chapterId, courseId);

        // Verify chapter exists and belongs to course
        chapterRepository.findByIdAndCourseId(chapterId, courseId)
                .orElseThrow(() -> {
                    log.error("Chapter not found with id: {} for course id: {}", chapterId, courseId);
                    return new ResourceNotFoundException("Chapter not found with id: " + chapterId + " for course id: " + courseId);
                });

        return lessonRepository.findByChapterId(chapterId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public LessonDTO getLessonById(Long lessonId, Long chapterId, Long courseId) {
        log.info("Fetching lesson with id: {} for chapter id: {} in course id: {}", lessonId, chapterId, courseId);

        // Verify chapter exists and belongs to course
        chapterRepository.findByIdAndCourseId(chapterId, courseId)
                .orElseThrow(() -> {
                    log.error("Chapter not found with id: {} for course id: {}", chapterId, courseId);
                    return new ResourceNotFoundException("Chapter not found with id: " + chapterId + " for course id: " + courseId);
                });

        Lesson lesson = lessonRepository.findByIdAndChapterId(lessonId, chapterId)
                .orElseThrow(() -> {
                    log.error("Lesson not found with id: {} for chapter id: {}", lessonId, chapterId);
                    return new ResourceNotFoundException("Lesson not found with id: " + lessonId + " for chapter id: " + chapterId);
                });
        return convertToDTO(lesson);
    }

    @Transactional
    public LessonDTO createLesson(Long chapterId, Long courseId, LessonDTO lessonDTO) {
        log.debug("Creating new lesson for chapter id: {} in course id: {} with data: {}",
                chapterId, courseId, lessonDTO);

        Chapter chapter = chapterRepository.findByIdAndCourseId(chapterId, courseId)
                .orElseThrow(() -> {
                    log.error("Chapter not found with id: {} for course id: {}", chapterId, courseId);
                    return new ResourceNotFoundException("Chapter not found with id: " + chapterId + " for course id: " + courseId);
                });

        if (lessonRepository.existsByChapterIdAndTitle(chapterId, lessonDTO.getTitle())) {
            log.error("Lesson with title '{}' already exists in chapter id: {}", lessonDTO.getTitle(), chapterId);
            throw new IllegalArgumentException("Lesson with title '" + lessonDTO.getTitle() + "' already exists in this chapter");
        }

        Lesson lesson = Lesson.builder()
                .title(lessonDTO.getTitle())
                .content(lessonDTO.getContent())
                .orderIndex(lessonDTO.getOrderIndex())
                .chapter(chapter)
                .build();

        Lesson savedLesson = lessonRepository.save(lesson);
        log.info("Lesson created successfully with id: {}", savedLesson.getId());
        return convertToDTO(savedLesson);
    }

    @Transactional
    public LessonDTO updateLesson(Long lessonId, Long chapterId, Long courseId, LessonDTO lessonDTO) {
        log.debug("Updating lesson with id: {} for chapter id: {} in course id: {} with data: {}",
                lessonId, chapterId, courseId, lessonDTO);

        // Verify chapter exists and belongs to course
        chapterRepository.findByIdAndCourseId(chapterId, courseId)
                .orElseThrow(() -> {
                    log.error("Chapter not found with id: {} for course id: {}", chapterId, courseId);
                    return new ResourceNotFoundException("Chapter not found with id: " + chapterId + " for course id: " + courseId);
                });

        Lesson existingLesson = lessonRepository.findByIdAndChapterId(lessonId, chapterId)
                .orElseThrow(() -> {
                    log.error("Lesson not found with id: {} for chapter id: {}", lessonId, chapterId);
                    return new ResourceNotFoundException("Lesson not found with id: " + lessonId + " for chapter id: " + chapterId);
                });

        if (!existingLesson.getTitle().equals(lessonDTO.getTitle()) &&
                lessonRepository.existsByChapterIdAndTitle(chapterId, lessonDTO.getTitle())) {
            log.error("Lesson with title '{}' already exists in chapter id: {}", lessonDTO.getTitle(), chapterId);
            throw new IllegalArgumentException("Lesson with title '" + lessonDTO.getTitle() + "' already exists in this chapter");
        }

        existingLesson.setTitle(lessonDTO.getTitle());
        existingLesson.setContent(lessonDTO.getContent());
        existingLesson.setOrderIndex(lessonDTO.getOrderIndex());

        Lesson updatedLesson = lessonRepository.save(existingLesson);
        log.info("Lesson updated successfully with id: {}", lessonId);
        return convertToDTO(updatedLesson);
    }

    @Transactional
    public void deleteLesson(Long lessonId, Long chapterId, Long courseId) {
        log.info("Deleting lesson with id: {} for chapter id: {} in course id: {}", lessonId, chapterId, courseId);

        // Verify chapter exists and belongs to course
        chapterRepository.findByIdAndCourseId(chapterId, courseId)
                .orElseThrow(() -> {
                    log.error("Chapter not found with id: {} for course id: {}", chapterId, courseId);
                    return new ResourceNotFoundException("Chapter not found with id: " + chapterId + " for course id: " + courseId);
                });

        Lesson lesson = lessonRepository.findByIdAndChapterId(lessonId, chapterId)
                .orElseThrow(() -> {
                    log.error("Lesson not found with id: {} for chapter id: {}", lessonId, chapterId);
                    return new ResourceNotFoundException("Lesson not found with id: " + lessonId + " for chapter id: " + chapterId);
                });

        lessonRepository.delete(lesson);
        log.info("Lesson deleted successfully with id: {}", lessonId);
    }

    private LessonDTO convertToDTO(Lesson lesson) {
        return LessonDTO.builder()
                .id(lesson.getId())
                .title(lesson.getTitle())
                .content(lesson.getContent())
                .orderIndex(lesson.getOrderIndex())
                .chapterId(lesson.getChapter().getId())
                .createdAt(lesson.getCreatedAt())
                .updatedAt(lesson.getUpdatedAt())
                .build();
    }
}