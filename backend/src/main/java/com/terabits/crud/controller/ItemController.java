package com.terabits.crud.controller;

import com.terabits.crud.model.Item;
import com.terabits.crud.repository.ItemRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/items")
@CrossOrigin(origins = "*")
public class ItemController {

    private final ItemRepository repository;

    public ItemController(ItemRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Item> listar() {
        return repository.findAll();
    }

    @PostMapping
    public ResponseEntity<Item> criar(@RequestBody Item item) {
        if (item.getNome() == null || item.getNome().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        Item salvo = repository.save(item);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Item> atualizar(@PathVariable Long id, @RequestBody Item dados) {
        return repository.findById(id)
                .map(existente -> {
                    if (dados.getNome() != null && !dados.getNome().isBlank()) {
                        existente.setNome(dados.getNome());
                    }
                    existente.setDescricao(dados.getDescricao());
                    return ResponseEntity.ok(repository.save(existente));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}