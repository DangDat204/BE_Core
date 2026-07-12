package com.safedriving.controller;

import com.safedriving.dto.common.ApiResponse;
import com.safedriving.entity.Account;
import com.safedriving.exception.ResourceNotFoundException;
import com.safedriving.repository.AccountRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Quản lý tài khoản (dành cho ADMIN). Việc TẠO tài khoản mới nên đi qua
 * /auth/register (đã xử lý mã hoá password đúng cách). Controller này dùng để
 * xem danh sách, khoá/mở khoá, đổi role, xoá tài khoản.
 * Không cho phép PUT ghi đè toàn bộ entity (tránh vô tình lưu password dạng plaintext).
 */
@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
@Tag(name = "Account Management")
public class AccountController {

    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Account>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("Account list retrieved", accountRepository.findAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Account>> getById(@PathVariable String id) {
        Account entity = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + id));
        return ResponseEntity.ok(ApiResponse.success("Account retrieved", entity));
    }

    /**
     * Cập nhật status/role của tài khoản. Không cho đổi username hay password ở đây
     * (đổi password nên có endpoint /auth/change-password riêng, sẽ bổ sung khi cần).
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<Account>> updateStatus(
            @PathVariable String id,
            @RequestParam com.safedriving.entity.enums.AccountStatus status) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + id));
        account.setStatus(status);
        return ResponseEntity.ok(ApiResponse.success("Account status updated", accountRepository.save(account)));
    }

    @PatchMapping("/{id}/role")
    public ResponseEntity<ApiResponse<Account>> updateRole(
            @PathVariable String id,
            @RequestParam com.safedriving.entity.enums.AccountRole role) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + id));
        account.setRole(role);
        return ResponseEntity.ok(ApiResponse.success("Account role updated", accountRepository.save(account)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String id) {
        if (!accountRepository.existsById(id)) {
            throw new ResourceNotFoundException("Account not found: " + id);
        }
        // Soft delete để không phá vỡ các bản ghi tham chiếu (staff, assignment...)
        Account account = accountRepository.findById(id).get();
        account.setIsDeleted(true);
        accountRepository.save(account);
        return ResponseEntity.ok(ApiResponse.success("Account deleted (soft delete)", null));
    }
}
