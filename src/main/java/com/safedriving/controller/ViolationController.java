package com.safedriving.controller;

import com.safedriving.dto.common.ApiResponse;
import com.safedriving.entity.Violation;
import com.safedriving.exception.ResourceNotFoundException;
import com.safedriving.repository.ViolationRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/violations")
@RequiredArgsConstructor
@Tag(name = "Violation Management")
public class ViolationController {

    private final ViolationRepository violationRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Violation>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("Violation list retrieved", violationRepository.findAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Violation>> getById(@PathVariable String id) {
        Violation entity = violationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Violation not found: " + id));
        return ResponseEntity.ok(ApiResponse.success("Violation retrieved", entity));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Violation>> create(@Valid @RequestBody Violation violation) {
        Violation saved = violationRepository.save(violation);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Violation created", saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Violation>> update(@PathVariable String id, @Valid @RequestBody Violation violation) {
        if (!violationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Violation not found: " + id);
        }
        violation.setId(id);
        Violation updated = violationRepository.save(violation);
        return ResponseEntity.ok(ApiResponse.success("Violation updated", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String id) {
        if (!violationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Violation not found: " + id);
        }
        violationRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("Violation deleted", null));
    }
}
