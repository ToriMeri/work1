package com.example.mainservice.service;

import com.example.mainservice.dto.CourseDTO;
import com.example.mainservice.entity.Course;
import com.example.mainservice.exception.ResourceNotFoundException;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private CourseService courseService;

    @Test
    void getAllCourses_ShouldReturnAllCourses() {
        // Given
        Course course1 = Course.builder().id(1L).title("Course 1").build();
        Course course2 = Course.builder().id(2L).title("Course 2").build();
        when(courseRepository.findAll()).thenReturn(List.of(course1, course2));

        // When
        List<CourseDTO> result = courseService.getAllCourses();

        // Then
        assertEquals(2, result.size());
        assertEquals("Course 1", result.get(0).getTitle());
        assertEquals("Course 2", result.get(1).getTitle());
        verify(courseRepository, times(1)).findAll();
    }

    @Test
    void getCourseById_WhenCourseExists_ShouldReturnCourse() {
        // Given
        Long courseId = 1L;
        Course course = Course.builder().id(courseId).title("Test Course").build();
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));

        // When
        CourseDTO result = courseService.getCourseById(courseId);

        // Then
        assertNotNull(result);
        assertEquals("Test Course", result.getTitle());
        verify(courseRepository, times(1)).findById(courseId);
    }

    @Test
    void getCourseById_WhenCourseNotExists_ShouldThrowException() {
        // Given
        Long courseId = 1L;
        when(courseRepository.findById(courseId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> courseService.getCourseById(courseId));
        verify(courseRepository, times(1)).findById(courseId);
    }

    @Test
    void createCourse_ShouldSaveAndReturnCourse() {
        // Given
        CourseDTO courseDTO = CourseDTO.builder()
                .title("New Course")
                .description("Description")
                .build();

        Course savedCourse = Course.builder()
                .id(1L)
                .title("New Course")
                .description("Description")
                .build();

        when(courseRepository.existsByTitle("New Course")).thenReturn(false);
        when(courseRepository.save(any(Course.class))).thenReturn(savedCourse);

        // When
        CourseDTO result = courseService.createCourse(courseDTO);

        // Then
        assertNotNull(result);
        assertEquals("New Course", result.getTitle());
        verify(courseRepository, times(1)).existsByTitle("New Course");
        verify(courseRepository, times(1)).save(any(Course.class));
    }

    @Test
    void createCourse_WhenTitleExists_ShouldThrowException() {
        // Given
        CourseDTO courseDTO = CourseDTO.builder()
                .title("Existing Course")
                .description("Description")
                .build();

        when(courseRepository.existsByTitle("Existing Course")).thenReturn(true);

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> courseService.createCourse(courseDTO));
        verify(courseRepository, times(1)).existsByTitle("Existing Course");
        verify(courseRepository, never()).save(any(Course.class));
    }

    @Test
    void updateCourse_WhenCourseExists_ShouldUpdateAndReturnCourse() {
        // Given
        Long courseId = 1L;
        CourseDTO courseDTO = CourseDTO.builder()
                .title("Updated Course")
                .description("Updated Description")
                .build();

        Course existingCourse = Course.builder()
                .id(courseId)
                .title("Old Course")
                .description("Old Description")
                .build();

        Course updatedCourse = Course.builder()
                .id(courseId)
                .title("Updated Course")
                .description("Updated Description")
                .build();

        when(courseRepository.findById(courseId)).thenReturn(Optional.of(existingCourse));
        when(courseRepository.existsByTitle("Updated Course")).thenReturn(false);
        when(courseRepository.save(any(Course.class))).thenReturn(updatedCourse);

        // When
        CourseDTO result = courseService.updateCourse(courseId, courseDTO);

        // Then
        assertNotNull(result);
        assertEquals("Updated Course", result.getTitle());
        verify(courseRepository, times(1)).findById(courseId);
        verify(courseRepository, times(1)).existsByTitle("Updated Course");
        verify(courseRepository, times(1)).save(any(Course.class));
    }

    @Test
    void deleteCourse_WhenCourseExists_ShouldDeleteCourse() {
        // Given
        Long courseId = 1L;
        when(courseRepository.existsById(courseId)).thenReturn(true);

        // When
        courseService.deleteCourse(courseId);

        // Then
        verify(courseRepository, times(1)).existsById(courseId);
        verify(courseRepository, times(1)).deleteById(courseId);
    }

    @Test
    void deleteCourse_WhenCourseNotExists_ShouldThrowException() {
        // Given
        Long courseId = 1L;
        when(courseRepository.existsById(courseId)).thenReturn(false);

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> courseService.deleteCourse(courseId));
        verify(courseRepository, times(1)).existsById(courseId);
        verify(courseRepository, never()).deleteById(courseId);
    }
}