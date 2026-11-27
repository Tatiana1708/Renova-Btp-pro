package com.renova.gestion.user;

import com.renova.gestion.common.PageResponse;
import com.renova.gestion.user.dto.CreateUserRequest;
import com.renova.gestion.user.dto.ResetPasswordRequest;
import com.renova.gestion.user.dto.UpdateUserRequest;
import com.renova.gestion.user.dto.UserResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public PageResponse<UserResponse> lister(
            @RequestParam(required = false) String recherche,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int taille) {
        return userService.lister(recherche, page, taille);
    }

    @GetMapping("/{id}")
    public UserResponse obtenir(@PathVariable Long id) {
        return userService.obtenir(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse creer(@Valid @RequestBody CreateUserRequest request) {
        return userService.creer(request);
    }

    @PutMapping("/{id}")
    public UserResponse modifier(@PathVariable Long id, @Valid @RequestBody UpdateUserRequest request) {
        return userService.modifier(id, request);
    }

    @PostMapping("/{id}/mot-de-passe")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reinitialiser(@PathVariable Long id, @Valid @RequestBody ResetPasswordRequest request) {
        userService.reinitialiserMotDePasse(id, request.motDePasse());
    }
}
