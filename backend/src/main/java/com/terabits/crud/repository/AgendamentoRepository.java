package com.terabits.crud.repository;

import com.terabits.crud.model.Agendamento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {
    List<Agendamento> findByUsuarioIdOrderByDataHoraAsc(Long usuarioId);
}
