package com.safedriving.service;

import com.safedriving.dto.auth.LoginRequest;
import com.safedriving.dto.auth.LoginResponse;
import com.safedriving.dto.auth.RegisterRequest;
import com.safedriving.entity.Account;

public interface AuthService {
    LoginResponse login(LoginRequest request);
    Account register(RegisterRequest request);
}
