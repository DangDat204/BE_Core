package com.safedriving.controller;

import com.safedriving.dto.common.ApiResponse;
import com.safedriving.entity.AlcoholRecord;
import com.safedriving.exception.ResourceNotFoundException;
import com.safedriving.repository.AlcoholRecordRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/alcohol-records")
@RequiredArgsConstructor
@Tag(name = "AlcoholRecord Management")
public class AlcoholRecordController {

    private final AlcoholRecordRepository alcoholRecordRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<AlcoholRecord>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("AlcoholRecord list retrieved", alcoholRecordRepository.findAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AlcoholRecord>> getById(@PathVariable Long id) {
        AlcoholRecord entity = alcoholRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AlcoholRecord not found: " + id));
        return ResponseEntity.ok(ApiResponse.success("AlcoholRecord retrieved", entity));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AlcoholRecord>> create(@Valid @RequestBody AlcoholRecord alcoholRecord) {
        AlcoholRecord saved = alcoholRecordRepository.save(alcoholRecord);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("AlcoholRecord created", saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<AlcoholRecord>> update(@PathVariable Long id, @Valid @RequestBody AlcoholRecord alcoholRecord) {
        if (!alcoholRecordRepository.existsById(id)) {
            throw new ResourceNotFoundException("AlcoholRecord not found: " + id);
        }
        alcoholRecord.setId(id);
        AlcoholRecord updated = alcoholRecordRepository.save(alcoholRecord);
        return ResponseEntity.ok(ApiResponse.success("AlcoholRecord updated", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        if (!alcoholRecordRepository.existsById(id)) {
            throw new ResourceNotFoundException("AlcoholRecord not found: " + id);
        }
        alcoholRecordRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("AlcoholRecord deleted", null));
    }
}
