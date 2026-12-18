package com.proyecto.Backend.controller;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proyecto.Backend.models.Dto.AuthResponseDTO;
import com.proyecto.Backend.models.Dto.ChangePasswordRequestDTO;
import com.proyecto.Backend.models.Dto.LoginRequestDTO;
import com.proyecto.Backend.models.Dto.RegisterRequestDTO;
import com.proyecto.Backend.models.PersonaModel;
import com.proyecto.Backend.models.Usuario;
import com.proyecto.Backend.repository.PersonaRepo;
import com.proyecto.Backend.repository.UsuariosRepo;
import com.proyecto.Backend.security.Jwt.JwtUtils;
import com.proyecto.Backend.services.UsuarioService;

import jakarta.validation.Valid;



@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UsuariosRepo usuarioRepo;

    @Autowired
    private PersonaRepo personaRepo;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO loginDTO) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginDTO.getLogin(), loginDTO.getPassword())
            );
            String username = authentication.getName();
            String token = jwtUtils.generateToken(authentication.getName());
            Boolean isEnabled = usuarioRepo.findById(authentication.getName()).get().isEnabled();

            
            List roles = usuarioService.getRolesPorUsuario(username);
            String user= usuarioService.getNombreUsuario(username);
            Integer cedula= usuarioService.getCiUsuario(username);
            AuthResponseDTO response = AuthResponseDTO.builder()
                    .username(authentication.getName())
                    .message("Inicio de sesión exitoso.")
                    .token(token)
                    .user(user)
                    .cedula(cedula)
                    .status(isEnabled)
                    .rolDto(roles)
                    .fecha(Date.from(java.time.Instant.now()).toString())
                    .build();

            return ResponseEntity.ok(response);

        } catch (BadCredentialsException e) { 
            AuthResponseDTO response = AuthResponseDTO.builder()
                    .message("Usuario o contraseña incorrectos.")
                    .status(false)
                    .build();
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
    }

    

    @PostMapping("/register")
    public ResponseEntity<AuthResponseDTO> register(@Valid @RequestBody RegisterRequestDTO registerDTO) {
        if (usuarioRepo.existsByUsername(registerDTO.getUsername())) {
            AuthResponseDTO response = AuthResponseDTO.builder()
                    .message("El nombre de usuario ya está registrado.")
                    .status(false)
                    .build();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        PersonaModel persona = null;
        if (registerDTO.getCodper() != null) {
            persona = personaRepo.findById(registerDTO.getCodper()).orElse(null);
            if (persona == null) {
                AuthResponseDTO response = AuthResponseDTO.builder()
                        .message("No existe una persona con codper " + registerDTO.getCodper() + ".")
                        .status(false)
                        .build();
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            if (usuarioRepo.existsByPersona_Codper(registerDTO.getCodper())) {
                AuthResponseDTO response = AuthResponseDTO.builder()
                        .message("La persona ya tiene un usuario registrado.")
                        .status(false)
                        .build();
                return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
            }
        }

        Usuario nuevoUsuario = Usuario.builder()
                .username(registerDTO.getUsername())
                .password(passwordEncoder.encode(registerDTO.getPassword()))
                .estado(1)
                .enabled(true)
                .persona(persona)
                .build();

        usuarioRepo.save(nuevoUsuario);

        String token = jwtUtils.generateToken(nuevoUsuario.getUsername());

        AuthResponseDTO response = AuthResponseDTO.builder()
                .username(nuevoUsuario.getUsername())
                .message("Usuario registrado con éxito.")
                .token(token)
                .status(true)
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/change-password")
    public ResponseEntity<Void> changePassword(
            @Valid @RequestBody ChangePasswordRequestDTO request,
            Authentication authentication
    ) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        if (!request.getUsername().equals(authentication.getName())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        Usuario usuario = usuarioRepo.findById(authentication.getName())
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe el usuario autenticado."
                ));
        usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        usuarioRepo.save(usuario);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/admin/change-password")
    public ResponseEntity<Void> changePasswordAsAdmin(
            @Valid @RequestBody ChangePasswordRequestDTO request
    ) {
        Usuario usuario = usuarioRepo.findById(request.getUsername())
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe el usuario " + request.getUsername()
                ));
        usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        usuarioRepo.save(usuario);
        return ResponseEntity.noContent().build();
    }
}