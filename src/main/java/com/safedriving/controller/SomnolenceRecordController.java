package com.safedriving.controller;

import com.safedriving.dto.common.ApiResponse;
import com.safedriving.entity.SomnolenceRecord;
import com.safedriving.exception.ResourceNotFoundException;
import com.safedriving.repository.SomnolenceRecordRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/somnolence-records")
@RequiredArgsConstructor
@Tag(name = "SomnolenceRecord Management")
public class SomnolenceRecordController {

    private final SomnolenceRecordRepository somnolenceRecordRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<SomnolenceRecord>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("SomnolenceRecord list retrieved", somnolenceRecordRepository.findAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SomnolenceRecord>> getById(@PathVariable Long id) {
        SomnolenceRecord entity = somnolenceRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SomnolenceRecord not found: " + id));
        return ResponseEntity.ok(ApiResponse.success("SomnolenceRecord retrieved", entity));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<SomnolenceRecord>> create(@Valid @RequestBody SomnolenceRecord somnolenceRecord) {
        SomnolenceRecord saved = somnolenceRecordRepository.save(somnolenceRecord);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("SomnolenceRecord created", saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<SomnolenceRecord>> update(@PathVariable Long id, @Valid @RequestBody SomnolenceRecord somnolenceRecord) {
        if (!somnolenceRecordRepository.existsById(id)) {
            throw new ResourceNotFoundException("SomnolenceRecord not found: " + id);
        }
        somnolenceRecord.setId(id);
        SomnolenceRecord updated = somnolenceRecordRepository.save(somnolenceRecord);
        return ResponseEntity.ok(ApiResponse.success("SomnolenceRecord updated", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        if (!somnolenceRecordRepository.existsById(id)) {
            throw new ResourceNotFoundException("SomnolenceRecord not found: " + id);
        }
        somnolenceRecordRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("SomnolenceRecord deleted", null));
    }
}
