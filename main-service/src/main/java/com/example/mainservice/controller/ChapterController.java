package com.example.mainservice.controller;

import com.example.mainservice.dto.ChapterDTO;
import com.example.mainservice.service.ChapterService;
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
@RequestMapping("/api/courses/{courseId}/chapters")
@RequiredArgsConstructor
@Tag(name = "Chapter Controller", description = "APIs for managing chapters within courses")
public class ChapterController {

    private final ChapterService chapterService;

    @GetMapping
    @Operation(summary = "Get all chapters for course", description = "Retrieve all chapters for a specific course")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successfully retrieved chapters"),
            @ApiResponse(responseCode = "404", description = "Course not found")
    })
    public ResponseEntity<List<ChapterDTO>> getChaptersByCourseId(
            @Parameter(description = "ID of the course")
            @PathVariable Long courseId) {
        log.info("Received request to get chapters for course id: {}", courseId);
        List<ChapterDTO> chapters = chapterService.getChaptersByCourseId(courseId);
        return ResponseEntity.ok(chapters);
    }

    @GetMapping("/{chapterId}")
    @Operation(summary = "Get chapter by ID", description = "Retrieve a specific chapter by its ID within a course")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successfully retrieved chapter"),
            @ApiResponse(responseCode = "404", description = "Chapter or course not found")
    })
    public ResponseEntity<ChapterDTO> getChapterById(
            @Parameter(description = "ID of the course")
            @PathVariable Long courseId,
            @Parameter(description = "ID of the chapter")
            @PathVariable Long chapterId) {
        log.info("Received request to get chapter with id: {} for course id: {}", chapterId, courseId);
        ChapterDTO chapter = chapterService.getChapterById(chapterId, courseId);
        return ResponseEntity.ok(chapter);
    }

    @PostMapping
    @Operation(summary = "Create a new chapter", description = "Create a new chapter within a specific course")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Chapter created successfully"),
            @ApiResponse(responseCode = "404", description = "Course not found"),
            @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    public ResponseEntity<ChapterDTO> createChapter(
            @Parameter(description = "ID of the course")
            @PathVariable Long courseId,
            @Parameter(description = "Chapter details")
            @RequestBody ChapterDTO chapterDTO) {
        log.info("Received request to create new chapter for course id: {}", courseId);
        ChapterDTO createdChapter = chapterService.createChapter(courseId, chapterDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdChapter);
    }

    @PutMapping("/{chapterId}")
    @Operation(summary = "Update chapter by ID", description = "Update an existing chapter within a course")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Chapter updated successfully"),
            @ApiResponse(responseCode = "404", description = "Chapter or course not found"),
            @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    public ResponseEntity<ChapterDTO> updateChapter(
            @Parameter(description = "ID of the course")
            @PathVariable Long courseId,
            @Parameter(description = "ID of the chapter to be updated")
            @PathVariable Long chapterId,
            @Parameter(description = "Updated chapter details")
            @RequestBody ChapterDTO chapterDTO) {
        log.info("Received request to update chapter with id: {} for course id: {}", chapterId, courseId);
        ChapterDTO updatedChapter = chapterService.updateChapter(chapterId, courseId, chapterDTO);
        return ResponseEntity.ok(updatedChapter);
    }

    @DeleteMapping("/{chapterId}")
    @Operation(summary = "Delete chapter by ID", description = "Delete a specific chapter within a course")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Chapter deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Chapter or course not found")
    })
    public ResponseEntity<Void> deleteChapter(
            @Parameter(description = "ID of the course")
            @PathVariable Long courseId,
            @Parameter(description = "ID of the chapter to be deleted")
            @PathVariable Long chapterId) {
        log.info("Received request to delete chapter with id: {} for course id: {}", chapterId, courseId);
        chapterService.deleteChapter(chapterId, courseId);
        return ResponseEntity.noContent().build();
    }
}