package com.example.mainservice.controller;

import com.example.mainservice.dto.LessonDTO;
import com.example.mainservice.service.LessonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/courses/{courseId}/chapters/{chapterId}/lessons")
@RequiredArgsConstructor
@Tag(name = "Lesson Controller", description = "APIs for managing lessons within chapters")
public class LessonController {

    private final LessonService lessonService;

    @GetMapping
    @Operation(summary = "Get all lessons for chapter", description = "Retrieve all lessons for a specific chapter")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successfully retrieved lessons"),
            @ApiResponse(responseCode = "404", description = "Chapter or course not found")
    })
    public ResponseEntity<List<LessonDTO>> getLessonsByChapterId(
            @Parameter(description = "ID of the course")
            @PathVariable Long courseId,
            @Parameter(description = "ID of the chapter")
            @PathVariable Long chapterId) {
        log.info("Received request to get lessons for chapter id: {} in course id: {}", chapterId, courseId);
        List<LessonDTO> lessons = lessonService.getLessonsByChapterId(chapterId, courseId);
        return ResponseEntity.ok(lessons);
    }

    @GetMapping("/{lessonId}")
    @Operation(summary = "Get lesson by ID", description = "Retrieve a specific lesson by its ID within a chapter")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successfully retrieved lesson"),
            @ApiResponse(responseCode = "404", description = "Lesson, chapter or course not found")
    })
    public ResponseEntity<LessonDTO> getLessonById(
            @Parameter(description = "ID of the course")
            @PathVariable Long courseId,
            @Parameter(description = "ID of the chapter")
            @PathVariable Long chapterId,
            @Parameter(description = "ID of the lesson")
            @PathVariable Long lessonId) {
        log.info("Received request to get lesson with id: {} for chapter id: {} in course id: {}",
                lessonId, chapterId, courseId);
        LessonDTO lesson = lessonService.getLessonById(lessonId, chapterId, courseId);
        return ResponseEntity.ok(lesson);
    }

    @PostMapping
    @Operation(summary = "Create a new lesson", description = "Create a new lesson within a specific chapter")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Lesson created successfully"),
            @ApiResponse(responseCode = "404", description = "Chapter or course not found"),
            @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    public ResponseEntity<LessonDTO> createLesson(
            @Parameter(description = "ID of the course")
            @PathVariable Long courseId,
            @Parameter(description = "ID of the chapter")
            @PathVariable Long chapterId,
            @Parameter(description = "Lesson details")
            @RequestBody LessonDTO lessonDTO) {
        log.info("Received request to create new lesson for chapter id: {} in course id: {}", chapterId, courseId);
        LessonDTO createdLesson = lessonService.createLesson(chapterId, courseId, lessonDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdLesson);
    }

    @PutMapping("/{lessonId}")
    @Operation(summary = "Update lesson by ID", description = "Update an existing lesson within a chapter")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lesson updated successfully"),
            @ApiResponse(responseCode = "404", description = "Lesson, chapter or course not found"),
            @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    public ResponseEntity<LessonDTO> updateLesson(
            @Parameter(description = "ID of the course")
            @PathVariable Long courseId,
            @Parameter(description = "ID of the chapter")
            @PathVariable Long chapterId,
            @Parameter(description = "ID of the lesson to be updated")
            @PathVariable Long lessonId,
            @Parameter(description = "Updated lesson details")
            @RequestBody LessonDTO lessonDTO) {
        log.info("Received request to update lesson with id: {} for chapter id: {} in course id: {}",
                lessonId, chapterId, courseId);
        LessonDTO updatedLesson = lessonService.updateLesson(lessonId, chapterId, courseId, lessonDTO);
        return ResponseEntity.ok(updatedLesson);
    }

    @DeleteMapping("/{lessonId}")
    @Operation(summary = "Delete lesson by ID", description = "Delete a specific lesson within a chapter")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Lesson deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Lesson, chapter or course not found")
    })
    public ResponseEntity<Void> deleteLesson(
            @Parameter(description = "ID of the course")
            @PathVariable Long courseId,
            @Parameter(description = "ID of the chapter")
            @PathVariable Long chapterId,
            @Parameter(description = "ID of the lesson to be deleted")
            @PathVariable Long lessonId) {
        log.info("Received request to delete lesson with id: {} for chapter id: {} in course id: {}",
                lessonId, chapterId, courseId);
        lessonService.deleteLesson(lessonId, chapterId, courseId);
        return ResponseEntity.noContent().build();
    }
}