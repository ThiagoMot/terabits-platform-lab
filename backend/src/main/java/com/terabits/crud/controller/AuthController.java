package com.terabits.crud.controller;

import com.terabits.crud.model.Usuario;
import com.terabits.crud.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/cadastro")
    public ResponseEntity<?> cadastrar(@RequestBody Usuario usuario) {
        if (usuario.getNome() == null || usuario.getNome().isBlank() ||
            usuario.getEmail() == null || usuario.getEmail().isBlank() ||
            usuario.getTelefone() == null || usuario.getTelefone().isBlank() ||
            usuario.getSenha() == null || usuario.getSenha().length() < 4) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Preencha todos os campos (senha mínima de 4 caracteres)"));
        }

        String email = usuario.getEmail().trim().toLowerCase();
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("erro", "E-mail já cadastrado"));
        }

        usuario.setNome(usuario.getNome().trim());
        usuario.setEmail(email);
        usuario.setTelefone(usuario.getTelefone().trim());
        usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));

        Usuario salvo = usuarioRepository.save(usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credenciais) {
        String email = credenciais.getOrDefault("email", "").trim().toLowerCase();
        String senha = credenciais.getOrDefault("senha", "");

        return usuarioRepository.findByEmailIgnoreCase(email)
                .filter(u -> passwordEncoder.matches(senha, u.getSenha()))
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("erro", "E-mail ou senha inválidos")));
    }
}
