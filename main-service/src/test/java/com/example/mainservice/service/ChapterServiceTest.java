package com.example.mainservice.service;

import com.example.mainservice.dto.ChapterDTO;
import com.example.mainservice.entity.Chapter;
import com.example.mainservice.entity.Course;
import com.example.mainservice.exception.ResourceNotFoundException;
import com.example.mainservice.repository.ChapterRepository;
import com.example.mainservice.repository.CourseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChapterServiceTest {

    @Mock
    private ChapterRepository chapterRepository;

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private ChapterService chapterService;

    @Test
    void getChaptersByCourseId_WhenCourseExists_ShouldReturnChapters() {
        // Given
        Long courseId = 1L;
        Course course = Course.builder().id(courseId).title("Course").build();
        Chapter chapter1 = Chapter.builder().id(1L).title("Chapter 1").course(course).build();
        Chapter chapter2 = Chapter.builder().id(2L).title("Chapter 2").course(course).build();

        when(courseRepository.existsById(courseId)).thenReturn(true);
        when(chapterRepository.findByCourseId(courseId)).thenReturn(List.of(chapter1, chapter2));

        // When
        List<ChapterDTO> result = chapterService.getChaptersByCourseId(courseId);

        // Then
        assertEquals(2, result.size());
        assertEquals("Chapter 1", result.get(0).getTitle());
        assertEquals("Chapter 2", result.get(1).getTitle());
        verify(courseRepository, times(1)).existsById(courseId);
        verify(chapterRepository, times(1)).findByCourseId(courseId);
    }

    @Test
    void getChaptersByCourseId_WhenCourseNotExists_ShouldThrowException() {
        // Given
        Long courseId = 1L;
        when(courseRepository.existsById(courseId)).thenReturn(false);

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> chapterService.getChaptersByCourseId(courseId));
        verify(courseRepository, times(1)).existsById(courseId);
        verify(chapterRepository, never()).findByCourseId(anyLong());
    }

    @Test
    void getChapterById_WhenChapterExists_ShouldReturnChapter() {
        // Given
        Long courseId = 1L;
        Long chapterId = 1L;
        Course course = Course.builder().id(courseId).build();
        Chapter chapter = Chapter.builder().id(chapterId).title("Test Chapter").course(course).build();

        when(chapterRepository.findByIdAndCourseId(chapterId, courseId)).thenReturn(Optional.of(chapter));

        // When
        ChapterDTO result = chapterService.getChapterById(chapterId, courseId);

        // Then
        assertNotNull(result);
        assertEquals("Test Chapter", result.getTitle());
        verify(chapterRepository, times(1)).findByIdAndCourseId(chapterId, courseId);
    }

    @Test
    void createChapter_ShouldSaveAndReturnChapter() {
        // Given
        Long courseId = 1L;
        ChapterDTO chapterDTO = ChapterDTO.builder()
                .title("New Chapter")
                .content("Content")
                .orderIndex(1)
                .build();

        Course course = Course.builder().id(courseId).title("Course").build();
        Chapter savedChapter = Chapter.builder()
                .id(1L)
                .title("New Chapter")
                .content("Content")
                .orderIndex(1)
                .course(course)
                .build();

        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));
        when(chapterRepository.existsByCourseIdAndTitle(courseId, "New Chapter")).thenReturn(false);
        when(chapterRepository.save(any(Chapter.class))).thenReturn(savedChapter);

        // When
        ChapterDTO result = chapterService.createChapter(courseId, chapterDTO);

        // Then
        assertNotNull(result);
        assertEquals("New Chapter", result.getTitle());
        verify(courseRepository, times(1)).findById(courseId);
        verify(chapterRepository, times(1)).existsByCourseIdAndTitle(courseId, "New Chapter");
        verify(chapterRepository, times(1)).save(any(Chapter.class));
    }
}