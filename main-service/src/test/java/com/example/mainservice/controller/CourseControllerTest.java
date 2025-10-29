package com.example.mainservice.controller;

import com.example.mainservice.dto.CourseDTO;
import com.example.mainservice.service.CourseService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CourseController.class)
class CourseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CourseService courseService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllCourses_ShouldReturnCourses() throws Exception {
        // Given
        CourseDTO course1 = CourseDTO.builder().id(1L).title("Course 1").build();
        CourseDTO course2 = CourseDTO.builder().id(2L).title("Course 2").build();
        when(courseService.getAllCourses()).thenReturn(List.of(course1, course2));

        // When & Then
        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Course 1"))
                .andExpect(jsonPath("$[1].title").value("Course 2"));

        verify(courseService, times(1)).getAllCourses();
    }

    @Test
    void getCourseById_ShouldReturnCourse() throws Exception {
        // Given
        CourseDTO course = CourseDTO.builder().id(1L).title("Test Course").build();
        when(courseService.getCourseById(1L)).thenReturn(course);

        // When & Then
        mockMvc.perform(get("/api/courses/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Test Course"));

        verify(courseService, times(1)).getCourseById(1L);
    }

    @Test
    void createCourse_ShouldReturnCreatedCourse() throws Exception {
        // Given
        CourseDTO request = CourseDTO.builder()
                .title("New Course")
                .description("Description")
                .build();

        CourseDTO response = CourseDTO.builder()
                .id(1L)
                .title("New Course")
                .description("Description")
                .build();

        when(courseService.createCourse(any(CourseDTO.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("New Course"));

        verify(courseService, times(1)).createCourse(any(CourseDTO.class));
    }

    @Test
    void updateCourse_ShouldReturnUpdatedCourse() throws Exception {
        // Given
        CourseDTO request = CourseDTO.builder()
                .title("Updated Course")
                .description("Updated Description")
                .build();

        CourseDTO response = CourseDTO.builder()
                .id(1L)
                .title("Updated Course")
                .description("Updated Description")
                .build();

        when(courseService.updateCourse(anyLong(), any(CourseDTO.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(put("/api/courses/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Updated Course"));

        verify(courseService, times(1)).updateCourse(anyLong(), any(CourseDTO.class));
    }

    @Test
    void deleteCourse_ShouldReturnNoContent() throws Exception {
        // Given
        doNothing().when(courseService).deleteCourse(1L);

        // When & Then
        mockMvc.perform(delete("/api/courses/1"))
                .andExpect(status().isNoContent());

        verify(courseService, times(1)).deleteCourse(1L);
    }
}