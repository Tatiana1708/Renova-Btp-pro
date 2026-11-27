package com.renova.gestion.auth;

import com.renova.gestion.auth.dto.LoginRequest;
import com.renova.gestion.auth.dto.LoginResponse;
import com.renova.gestion.auth.dto.SessionUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponse connecter(@Valid @RequestBody LoginRequest request) {
        return authService.connecter(request);
    }

    @GetMapping("/moi")
    public SessionUser session() {
        return authService.session();
    }
}
