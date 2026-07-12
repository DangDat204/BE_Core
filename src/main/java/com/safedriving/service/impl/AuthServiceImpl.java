package com.safedriving.service.impl;

import com.safedriving.dto.auth.LoginRequest;
import com.safedriving.dto.auth.LoginResponse;
import com.safedriving.dto.auth.RegisterRequest;
import com.safedriving.entity.Account;
import com.safedriving.entity.enums.AccountStatus;
import com.safedriving.exception.BadRequestException;
import com.safedriving.repository.AccountRepository;
import com.safedriving.security.JwtUtil;
import com.safedriving.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Override
    @Transactional
    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        Account account = accountRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BadRequestException("Account not found"));

        account.setLastLoginAt(LocalDateTime.now());
        accountRepository.save(account);

        String token = jwtUtil.generateToken(account.getUsername(), account.getId(), account.getRole().name());

        return LoginResponse.builder()
                .accountId(account.getId())
                .username(account.getUsername())
                .role(account.getRole().name())
                .token(token)
                .tokenType("Bearer")
                .build();
    }

    @Override
    @Transactional
    public Account register(RegisterRequest request) {
        if (accountRepository.existsByUsername(request.getUsername())) {
            throw new BadRequestException("Username already exists: " + request.getUsername());
        }

        Account account = Account.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .status(AccountStatus.ACTIVE)
                .isDeleted(false)
                .build();

        return accountRepository.save(account);
    }
}
