package com.terabits.crud.controller;

import com.terabits.crud.model.Agendamento;
import com.terabits.crud.model.StatusAgendamento;
import com.terabits.crud.model.Usuario;
import com.terabits.crud.repository.AgendamentoRepository;
import com.terabits.crud.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/agendamentos")
@CrossOrigin(origins = "*")
public class AgendamentoController {

    private final AgendamentoRepository agendamentoRepository;
    private final UsuarioRepository usuarioRepository;

    public AgendamentoController(AgendamentoRepository agendamentoRepository, UsuarioRepository usuarioRepository) {
        this.agendamentoRepository = agendamentoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping("/usuario/{usuarioId}")
    public List<Agendamento> listarPorUsuario(@PathVariable Long usuarioId) {
        return agendamentoRepository.findByUsuarioIdOrderByDataHoraAsc(usuarioId);
    }

    @PostMapping
    public ResponseEntity<?> criar(@RequestBody Map<String, Object> body) {
        try {
            Long usuarioId = Long.valueOf(body.get("usuarioId").toString());
            String servico = body.get("servico").toString().trim();
            String barbeiro = body.get("barbeiro").toString().trim();
            LocalDateTime dataHora = LocalDateTime.parse(body.get("dataHora").toString());

            if (servico.isEmpty() || barbeiro.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("erro", "Serviço e barbeiro são obrigatórios"));
            }

            Usuario usuario = usuarioRepository.findById(usuarioId).orElse(null);
            if (usuario == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", "Usuário não encontrado"));
            }

            Agendamento ag = new Agendamento();
            ag.setUsuario(usuario);
            ag.setServico(servico);
            ag.setBarbeiro(barbeiro);
            ag.setDataHora(dataHora);
            ag.setStatus(StatusAgendamento.AGENDADO);

            return ResponseEntity.status(HttpStatus.CREATED).body(agendamentoRepository.save(ag));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Dados inválidos para agendamento"));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return agendamentoRepository.findById(id).map(ag -> {
            if (body.get("servico") != null) ag.setServico(body.get("servico").toString().trim());
            if (body.get("barbeiro") != null) ag.setBarbeiro(body.get("barbeiro").toString().trim());
            if (body.get("dataHora") != null) ag.setDataHora(LocalDateTime.parse(body.get("dataHora").toString()));
            if (body.get("status") != null) {
                ag.setStatus(StatusAgendamento.valueOf(body.get("status").toString().toUpperCase()));
            }
            return ResponseEntity.ok(agendamentoRepository.save(ag));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        if (!agendamentoRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        agendamentoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
