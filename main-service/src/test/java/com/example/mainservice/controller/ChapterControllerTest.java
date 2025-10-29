package com.example.mainservice.controller;

import com.example.mainservice.dto.ChapterDTO;
import com.example.mainservice.service.ChapterService;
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

@WebMvcTest(ChapterController.class)
class ChapterControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ChapterService chapterService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getChaptersByCourseId_ShouldReturnChapters() throws Exception {
        // Given
        Long courseId = 1L;
        ChapterDTO chapter1 = ChapterDTO.builder().id(1L).title("Chapter 1").courseId(courseId).build();
        ChapterDTO chapter2 = ChapterDTO.builder().id(2L).title("Chapter 2").courseId(courseId).build();
        when(chapterService.getChaptersByCourseId(courseId)).thenReturn(List.of(chapter1, chapter2));

        // When & Then
        mockMvc.perform(get("/api/courses/{courseId}/chapters", courseId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Chapter 1"))
                .andExpect(jsonPath("$[1].title").value("Chapter 2"));

        verify(chapterService, times(1)).getChaptersByCourseId(courseId);
    }

    @Test
    void getChapterById_ShouldReturnChapter() throws Exception {
        // Given
        Long courseId = 1L;
        Long chapterId = 1L;
        ChapterDTO chapter = ChapterDTO.builder().id(chapterId).title("Test Chapter").courseId(courseId).build();
        when(chapterService.getChapterById(chapterId, courseId)).thenReturn(chapter);

        // When & Then
        mockMvc.perform(get("/api/courses/{courseId}/chapters/{chapterId}", courseId, chapterId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Test Chapter"))
                .andExpect(jsonPath("$.courseId").value(1));

        verify(chapterService, times(1)).getChapterById(chapterId, courseId);
    }

    @Test
    void createChapter_ShouldReturnCreatedChapter() throws Exception {
        // Given
        Long courseId = 1L;
        ChapterDTO request = ChapterDTO.builder()
                .title("New Chapter")
                .content("Content")
                .orderIndex(1)
                .build();

        ChapterDTO response = ChapterDTO.builder()
                .id(1L)
                .title("New Chapter")
                .content("Content")
                .orderIndex(1)
                .courseId(courseId)
                .build();

        when(chapterService.createChapter(anyLong(), any(ChapterDTO.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/courses/{courseId}/chapters", courseId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("New Chapter"))
                .andExpect(jsonPath("$.courseId").value(1));

        verify(chapterService, times(1)).createChapter(anyLong(), any(ChapterDTO.class));
    }

    @Test
    void updateChapter_ShouldReturnUpdatedChapter() throws Exception {
        // Given
        Long courseId = 1L;
        Long chapterId = 1L;
        ChapterDTO request = ChapterDTO.builder()
                .title("Updated Chapter")
                .content("Updated Content")
                .orderIndex(2)
                .build();

        ChapterDTO response = ChapterDTO.builder()
                .id(chapterId)
                .title("Updated Chapter")
                .content("Updated Content")
                .orderIndex(2)
                .courseId(courseId)
                .build();

        when(chapterService.updateChapter(anyLong(), anyLong(), any(ChapterDTO.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(put("/api/courses/{courseId}/chapters/{chapterId}", courseId, chapterId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Updated Chapter"));

        verify(chapterService, times(1)).updateChapter(anyLong(), anyLong(), any(ChapterDTO.class));
    }

    @Test
    void deleteChapter_ShouldReturnNoContent() throws Exception {
        // Given
        Long courseId = 1L;
        Long chapterId = 1L;
        doNothing().when(chapterService).deleteChapter(chapterId, courseId);

        // When & Then
        mockMvc.perform(delete("/api/courses/{courseId}/chapters/{chapterId}", courseId, chapterId))
                .andExpect(status().isNoContent());

        verify(chapterService, times(1)).deleteChapter(chapterId, courseId);
    }
}