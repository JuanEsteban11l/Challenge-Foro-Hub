package com.aluracursos.forohub.api.controller;

import com.aluracursos.forohub.api.dto.LoginRequest;
import com.aluracursos.forohub.api.dto.RegistroRequest;
import com.aluracursos.forohub.api.dto.TokenResponse;
import com.aluracursos.forohub.api.model.User;
import com.aluracursos.forohub.api.model.exception.UsuarioDuplicadoException;
import com.aluracursos.forohub.api.repository.UserRepository;
import com.aluracursos.forohub.api.security.TokenService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder,
                          AuthenticationManager authenticationManager, TokenService tokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public void registrar(@RequestBody @Valid RegistroRequest datos) {
        if (userRepository.existsByLogin(datos.login())) {
            throw new UsuarioDuplicadoException("Ese usuario ya existe");
        }
        userRepository.save(new User(datos.login(), passwordEncoder.encode(datos.clave())));
    }

    @PostMapping("/login")
    public TokenResponse iniciarSesion(@RequestBody @Valid LoginRequest datos) {
        // Compara la clave con la cifrada; si no coincide, lanza AuthenticationException.
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(datos.login(), datos.clave()));
        return new TokenResponse(tokenService.generar(datos.login()));
    }
}
