package com.safedriving.controller;

import com.safedriving.dto.common.ApiResponse;
import com.safedriving.entity.Assignment;
import com.safedriving.exception.ResourceNotFoundException;
import com.safedriving.repository.AssignmentRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/assignments")
@RequiredArgsConstructor
@Tag(name = "Assignment Management")
public class AssignmentController {

    private final AssignmentRepository assignmentRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Assignment>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("Assignment list retrieved", assignmentRepository.findAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Assignment>> getById(@PathVariable String id) {
        Assignment entity = assignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found: " + id));
        return ResponseEntity.ok(ApiResponse.success("Assignment retrieved", entity));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Assignment>> create(@Valid @RequestBody Assignment assignment) {
        Assignment saved = assignmentRepository.save(assignment);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Assignment created", saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Assignment>> update(@PathVariable String id, @Valid @RequestBody Assignment assignment) {
        if (!assignmentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Assignment not found: " + id);
        }
        assignment.setId(id);
        Assignment updated = assignmentRepository.save(assignment);
        return ResponseEntity.ok(ApiResponse.success("Assignment updated", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String id) {
        if (!assignmentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Assignment not found: " + id);
        }
        assignmentRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("Assignment deleted", null));
    }
}
