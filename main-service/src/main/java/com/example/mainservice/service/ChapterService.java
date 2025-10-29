package com.example.mainservice.service;

import com.example.mainservice.dto.ChapterDTO;
import com.example.mainservice.entity.Chapter;
import com.example.mainservice.entity.Course;
import com.example.mainservice.exception.ResourceNotFoundException;
import com.example.mainservice.repository.ChapterRepository;
import com.example.mainservice.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChapterService {

    private final ChapterRepository chapterRepository;
    private final CourseRepository courseRepository;

    @Transactional(readOnly = true)
    public List<ChapterDTO> getChaptersByCourseId(Long courseId) {
        log.info("Fetching chapters for course id: {}", courseId);
        if (!courseRepository.existsById(courseId)) {
            log.error("Course not found with id: {}", courseId);
            throw new ResourceNotFoundException("Course not found with id: " + courseId);
        }

        return chapterRepository.findByCourseId(courseId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ChapterDTO getChapterById(Long chapterId, Long courseId) {
        log.info("Fetching chapter with id: {} for course id: {}", chapterId, courseId);
        Chapter chapter = chapterRepository.findByIdAndCourseId(chapterId, courseId)
                .orElseThrow(() -> {
                    log.error("Chapter not found with id: {} for course id: {}", chapterId, courseId);
                    return new ResourceNotFoundException("Chapter not found with id: " + chapterId + " for course id: " + courseId);
                });
        return convertToDTO(chapter);
    }

    @Transactional
    public ChapterDTO createChapter(Long courseId, ChapterDTO chapterDTO) {
        log.debug("Creating new chapter for course id: {} with data: {}", courseId, chapterDTO);

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> {
                    log.error("Course not found with id: {}", courseId);
                    return new ResourceNotFoundException("Course not found with id: " + courseId);
                });

        if (chapterRepository.existsByCourseIdAndTitle(courseId, chapterDTO.getTitle())) {
            log.error("Chapter with title '{}' already exists in course id: {}", chapterDTO.getTitle(), courseId);
            throw new IllegalArgumentException("Chapter with title '" + chapterDTO.getTitle() + "' already exists in this course");
        }

        Chapter chapter = Chapter.builder()
                .title(chapterDTO.getTitle())
                .content(chapterDTO.getContent())
                .orderIndex(chapterDTO.getOrderIndex())
                .course(course)
                .build();

        Chapter savedChapter = chapterRepository.save(chapter);
        log.info("Chapter created successfully with id: {}", savedChapter.getId());
        return convertToDTO(savedChapter);
    }

    @Transactional
    public ChapterDTO updateChapter(Long chapterId, Long courseId, ChapterDTO chapterDTO) {
        log.debug("Updating chapter with id: {} for course id: {} with data: {}", chapterId, courseId, chapterDTO);

        Chapter existingChapter = chapterRepository.findByIdAndCourseId(chapterId, courseId)
                .orElseThrow(() -> {
                    log.error("Chapter not found with id: {} for course id: {}", chapterId, courseId);
                    return new ResourceNotFoundException("Chapter not found with id: " + chapterId + " for course id: " + courseId);
                });

        if (!existingChapter.getTitle().equals(chapterDTO.getTitle()) &&
                chapterRepository.existsByCourseIdAndTitle(courseId, chapterDTO.getTitle())) {
            log.error("Chapter with title '{}' already exists in course id: {}", chapterDTO.getTitle(), courseId);
            throw new IllegalArgumentException("Chapter with title '" + chapterDTO.getTitle() + "' already exists in this course");
        }

        existingChapter.setTitle(chapterDTO.getTitle());
        existingChapter.setContent(chapterDTO.getContent());
        existingChapter.setOrderIndex(chapterDTO.getOrderIndex());

        Chapter updatedChapter = chapterRepository.save(existingChapter);
        log.info("Chapter updated successfully with id: {}", chapterId);
        return convertToDTO(updatedChapter);
    }

    @Transactional
    public void deleteChapter(Long chapterId, Long courseId) {
        log.info("Deleting chapter with id: {} for course id: {}", chapterId, courseId);
        Chapter chapter = chapterRepository.findByIdAndCourseId(chapterId, courseId)
                .orElseThrow(() -> {
                    log.error("Chapter not found with id: {} for course id: {}", chapterId, courseId);
                    return new ResourceNotFoundException("Chapter not found with id: " + chapterId + " for course id: " + courseId);
                });
        chapterRepository.delete(chapter);
        log.info("Chapter deleted successfully with id: {}", chapterId);
    }

    private ChapterDTO convertToDTO(Chapter chapter) {
        return ChapterDTO.builder()
                .id(chapter.getId())
                .title(chapter.getTitle())
                .content(chapter.getContent())
                .orderIndex(chapter.getOrderIndex())
                .courseId(chapter.getCourse().getId())
                .createdAt(chapter.getCreatedAt())
                .updatedAt(chapter.getUpdatedAt())
                .build();
    }
}