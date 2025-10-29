package com.example.mainservice.service;

import com.example.mainservice.dto.LessonDTO;
import com.example.mainservice.entity.Chapter;
import com.example.mainservice.entity.Course;
import com.example.mainservice.entity.Lesson;
import com.example.mainservice.exception.ResourceNotFoundException;
import com.example.mainservice.repository.ChapterRepository;
import com.example.mainservice.repository.LessonRepository;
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
class LessonServiceTest {

    @Mock
    private LessonRepository lessonRepository;

    @Mock
    private ChapterRepository chapterRepository;

    @InjectMocks
    private LessonService lessonService;

    @Test
    void getLessonsByChapterId_WhenChapterExists_ShouldReturnLessons() {
        // Given
        Long courseId = 1L;
        Long chapterId = 1L;
        Course course = Course.builder().id(courseId).build();
        Chapter chapter = Chapter.builder().id(chapterId).course(course).build();
        Lesson lesson1 = Lesson.builder().id(1L).title("Lesson 1").chapter(chapter).build();
        Lesson lesson2 = Lesson.builder().id(2L).title("Lesson 2").chapter(chapter).build();

        when(chapterRepository.findByIdAndCourseId(chapterId, courseId)).thenReturn(Optional.of(chapter));
        when(lessonRepository.findByChapterId(chapterId)).thenReturn(List.of(lesson1, lesson2));

        // When
        List<LessonDTO> result = lessonService.getLessonsByChapterId(chapterId, courseId);

        // Then
        assertEquals(2, result.size());
        assertEquals("Lesson 1", result.get(0).getTitle());
        assertEquals("Lesson 2", result.get(1).getTitle());
        verify(chapterRepository, times(1)).findByIdAndCourseId(chapterId, courseId);
        verify(lessonRepository, times(1)).findByChapterId(chapterId);
    }

    @Test
    void getLessonsByChapterId_WhenChapterNotExists_ShouldThrowException() {
        // Given
        Long courseId = 1L;
        Long chapterId = 1L;
        when(chapterRepository.findByIdAndCourseId(chapterId, courseId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class,
                () -> lessonService.getLessonsByChapterId(chapterId, courseId));
        verify(chapterRepository, times(1)).findByIdAndCourseId(chapterId, courseId);
        verify(lessonRepository, never()).findByChapterId(anyLong());
    }

    @Test
    void getLessonById_WhenLessonExists_ShouldReturnLesson() {
        // Given
        Long courseId = 1L;
        Long chapterId = 1L;
        Long lessonId = 1L;
        Course course = Course.builder().id(courseId).build();
        Chapter chapter = Chapter.builder().id(chapterId).course(course).build();
        Lesson lesson = Lesson.builder().id(lessonId).title("Test Lesson").chapter(chapter).build();

        when(chapterRepository.findByIdAndCourseId(chapterId, courseId)).thenReturn(Optional.of(chapter));
        when(lessonRepository.findByIdAndChapterId(lessonId, chapterId)).thenReturn(Optional.of(lesson));

        // When
        LessonDTO result = lessonService.getLessonById(lessonId, chapterId, courseId);

        // Then
        assertNotNull(result);
        assertEquals("Test Lesson", result.getTitle());
        verify(chapterRepository, times(1)).findByIdAndCourseId(chapterId, courseId);
        verify(lessonRepository, times(1)).findByIdAndChapterId(lessonId, chapterId);
    }

    @Test
    void getLessonById_WhenLessonNotExists_ShouldThrowException() {
        // Given
        Long courseId = 1L;
        Long chapterId = 1L;
        Long lessonId = 1L;
        Course course = Course.builder().id(courseId).build();
        Chapter chapter = Chapter.builder().id(chapterId).course(course).build();

        when(chapterRepository.findByIdAndCourseId(chapterId, courseId)).thenReturn(Optional.of(chapter));
        when(lessonRepository.findByIdAndChapterId(lessonId, chapterId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class,
                () -> lessonService.getLessonById(lessonId, chapterId, courseId));
        verify(chapterRepository, times(1)).findByIdAndCourseId(chapterId, courseId);
        verify(lessonRepository, times(1)).findByIdAndChapterId(lessonId, chapterId);
    }

    @Test
    void createLesson_ShouldSaveAndReturnLesson() {
        // Given
        Long courseId = 1L;
        Long chapterId = 1L;
        LessonDTO lessonDTO = LessonDTO.builder()
                .title("New Lesson")
                .content("Content")
                .orderIndex(1)
                .build();

        Course course = Course.builder().id(courseId).build();
        Chapter chapter = Chapter.builder().id(chapterId).course(course).build();
        Lesson savedLesson = Lesson.builder()
                .id(1L)
                .title("New Lesson")
                .content("Content")
                .orderIndex(1)
                .chapter(chapter)
                .build();

        when(chapterRepository.findByIdAndCourseId(chapterId, courseId)).thenReturn(Optional.of(chapter));
        when(lessonRepository.existsByChapterIdAndTitle(chapterId, "New Lesson")).thenReturn(false);
        when(lessonRepository.save(any(Lesson.class))).thenReturn(savedLesson);

        // When
        LessonDTO result = lessonService.createLesson(chapterId, courseId, lessonDTO);

        // Then
        assertNotNull(result);
        assertEquals("New Lesson", result.getTitle());
        verify(chapterRepository, times(1)).findByIdAndCourseId(chapterId, courseId);
        verify(lessonRepository, times(1)).existsByChapterIdAndTitle(chapterId, "New Lesson");
        verify(lessonRepository, times(1)).save(any(Lesson.class));
    }

    @Test
    void createLesson_WhenTitleExists_ShouldThrowException() {
        // Given
        Long courseId = 1L;
        Long chapterId = 1L;
        LessonDTO lessonDTO = LessonDTO.builder()
                .title("Existing Lesson")
                .content("Content")
                .orderIndex(1)
                .build();

        Course course = Course.builder().id(courseId).build();
        Chapter chapter = Chapter.builder().id(chapterId).course(course).build();

        when(chapterRepository.findByIdAndCourseId(chapterId, courseId)).thenReturn(Optional.of(chapter));
        when(lessonRepository.existsByChapterIdAndTitle(chapterId, "Existing Lesson")).thenReturn(true);

        // When & Then
        assertThrows(IllegalArgumentException.class,
                () -> lessonService.createLesson(chapterId, courseId, lessonDTO));
        verify(chapterRepository, times(1)).findByIdAndCourseId(chapterId, courseId);
        verify(lessonRepository, times(1)).existsByChapterIdAndTitle(chapterId, "Existing Lesson");
        verify(lessonRepository, never()).save(any(Lesson.class));
    }

    @Test
    void updateLesson_WhenLessonExists_ShouldUpdateAndReturnLesson() {
        // Given
        Long courseId = 1L;
        Long chapterId = 1L;
        Long lessonId = 1L;
        LessonDTO lessonDTO = LessonDTO.builder()
                .title("Updated Lesson")
                .content("Updated Content")
                .orderIndex(2)
                .build();

        Course course = Course.builder().id(courseId).build();
        Chapter chapter = Chapter.builder().id(chapterId).course(course).build();
        Lesson existingLesson = Lesson.builder()
                .id(lessonId)
                .title("Old Lesson")
                .content("Old Content")
                .orderIndex(1)
                .chapter(chapter)
                .build();

        Lesson updatedLesson = Lesson.builder()
                .id(lessonId)
                .title("Updated Lesson")
                .content("Updated Content")
                .orderIndex(2)
                .chapter(chapter)
                .build();

        when(chapterRepository.findByIdAndCourseId(chapterId, courseId)).thenReturn(Optional.of(chapter));
        when(lessonRepository.findByIdAndChapterId(lessonId, chapterId)).thenReturn(Optional.of(existingLesson));
        when(lessonRepository.existsByChapterIdAndTitle(chapterId, "Updated Lesson")).thenReturn(false);
        when(lessonRepository.save(any(Lesson.class))).thenReturn(updatedLesson);

        // When
        LessonDTO result = lessonService.updateLesson(lessonId, chapterId, courseId, lessonDTO);

        // Then
        assertNotNull(result);
        assertEquals("Updated Lesson", result.getTitle());
        verify(chapterRepository, times(1)).findByIdAndCourseId(chapterId, courseId);
        verify(lessonRepository, times(1)).findByIdAndChapterId(lessonId, chapterId);
        verify(lessonRepository, times(1)).existsByChapterIdAndTitle(chapterId, "Updated Lesson");
        verify(lessonRepository, times(1)).save(any(Lesson.class));
    }

    @Test
    void deleteLesson_WhenLessonExists_ShouldDeleteLesson() {
        // Given
        Long courseId = 1L;
        Long chapterId = 1L;
        Long lessonId = 1L;
        Course course = Course.builder().id(courseId).build();
        Chapter chapter = Chapter.builder().id(chapterId).course(course).build();
        Lesson lesson = Lesson.builder().id(lessonId).title("Lesson").chapter(chapter).build();

        when(chapterRepository.findByIdAndCourseId(chapterId, courseId)).thenReturn(Optional.of(chapter));
        when(lessonRepository.findByIdAndChapterId(lessonId, chapterId)).thenReturn(Optional.of(lesson));

        // When
        lessonService.deleteLesson(lessonId, chapterId, courseId);

        // Then
        verify(chapterRepository, times(1)).findByIdAndCourseId(chapterId, courseId);
        verify(lessonRepository, times(1)).findByIdAndChapterId(lessonId, chapterId);
        verify(lessonRepository, times(1)).delete(lesson);
    }
}