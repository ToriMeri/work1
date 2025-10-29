package com.example.mainservice.controller;

import com.example.mainservice.dto.LessonDTO;
import com.example.mainservice.service.LessonService;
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

@WebMvcTest(LessonController.class)
class LessonControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LessonService lessonService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getLessonsByChapterId_ShouldReturnLessons() throws Exception {
        // Given
        Long courseId = 1L;
        Long chapterId = 1L;
        LessonDTO lesson1 = LessonDTO.builder().id(1L).title("Lesson 1").chapterId(chapterId).build();
        LessonDTO lesson2 = LessonDTO.builder().id(2L).title("Lesson 2").chapterId(chapterId).build();
        when(lessonService.getLessonsByChapterId(chapterId, courseId)).thenReturn(List.of(lesson1, lesson2));

        // When & Then
        mockMvc.perform(get("/api/courses/{courseId}/chapters/{chapterId}/lessons", courseId, chapterId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Lesson 1"))
                .andExpect(jsonPath("$[1].title").value("Lesson 2"));

        verify(lessonService, times(1)).getLessonsByChapterId(chapterId, courseId);
    }

    @Test
    void getLessonById_ShouldReturnLesson() throws Exception {
        // Given
        Long courseId = 1L;
        Long chapterId = 1L;
        Long lessonId = 1L;
        LessonDTO lesson = LessonDTO.builder().id(lessonId).title("Test Lesson").chapterId(chapterId).build();
        when(lessonService.getLessonById(lessonId, chapterId, courseId)).thenReturn(lesson);

        // When & Then
        mockMvc.perform(get("/api/courses/{courseId}/chapters/{chapterId}/lessons/{lessonId}",
                        courseId, chapterId, lessonId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Test Lesson"))
                .andExpect(jsonPath("$.chapterId").value(1));

        verify(lessonService, times(1)).getLessonById(lessonId, chapterId, courseId);
    }

    @Test
    void createLesson_ShouldReturnCreatedLesson() throws Exception {
        // Given
        Long courseId = 1L;
        Long chapterId = 1L;
        LessonDTO request = LessonDTO.builder()
                .title("New Lesson")
                .content("Content")
                .orderIndex(1)
                .build();

        LessonDTO response = LessonDTO.builder()
                .id(1L)
                .title("New Lesson")
                .content("Content")
                .orderIndex(1)
                .chapterId(chapterId)
                .build();

        when(lessonService.createLesson(anyLong(), anyLong(), any(LessonDTO.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/courses/{courseId}/chapters/{chapterId}/lessons", courseId, chapterId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("New Lesson"))
                .andExpect(jsonPath("$.chapterId").value(1));

        verify(lessonService, times(1)).createLesson(anyLong(), anyLong(), any(LessonDTO.class));
    }

    @Test
    void updateLesson_ShouldReturnUpdatedLesson() throws Exception {
        // Given
        Long courseId = 1L;
        Long chapterId = 1L;
        Long lessonId = 1L;
        LessonDTO request = LessonDTO.builder()
                .title("Updated Lesson")
                .content("Updated Content")
                .orderIndex(2)
                .build();

        LessonDTO response = LessonDTO.builder()
                .id(lessonId)
                .title("Updated Lesson")
                .content("Updated Content")
                .orderIndex(2)
                .chapterId(chapterId)
                .build();

        when(lessonService.updateLesson(anyLong(), anyLong(), anyLong(), any(LessonDTO.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(put("/api/courses/{courseId}/chapters/{chapterId}/lessons/{lessonId}",
                        courseId, chapterId, lessonId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Updated Lesson"));

        verify(lessonService, times(1)).updateLesson(anyLong(), anyLong(), anyLong(), any(LessonDTO.class));
    }

    @Test
    void deleteLesson_ShouldReturnNoContent() throws Exception {
        // Given
        Long courseId = 1L;
        Long chapterId = 1L;
        Long lessonId = 1L;
        doNothing().when(lessonService).deleteLesson(lessonId, chapterId, courseId);

        // When & Then
        mockMvc.perform(delete("/api/courses/{courseId}/chapters/{chapterId}/lessons/{lessonId}",
                        courseId, chapterId, lessonId))
                .andExpect(status().isNoContent());

        verify(lessonService, times(1)).deleteLesson(lessonId, chapterId, courseId);
    }
}