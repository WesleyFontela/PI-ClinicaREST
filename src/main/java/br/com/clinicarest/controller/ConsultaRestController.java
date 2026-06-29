package br.com.clinicarest.controller;

import br.com.clinicarest.dto.ConsultaCreateRequest;
import br.com.clinicarest.dto.ConsultaDTO;
import br.com.clinicarest.dto.ConsultaUpdateRequest;
import br.com.clinicarest.model.Medico;
import br.com.clinicarest.repository.MedicoRepository;
import br.com.clinicarest.service.ConsultaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/consultas")
public class ConsultaRestController {

    private final ConsultaService consultaService;
    private final MedicoRepository medicoRepository;

    public ConsultaRestController(ConsultaService consultaService,
            MedicoRepository medicoRepository) {
        this.consultaService = consultaService;
        this.medicoRepository = medicoRepository;
    }

    @GetMapping
    public ResponseEntity<List<ConsultaDTO>> listar(
            @RequestHeader(value = "X-Login", required = false) String login,
            @RequestHeader(value = "X-Perfil", required = false) String perfil) {

        if (login == null || perfil == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        if ("MEDICO".equalsIgnoreCase(perfil)) {
            Medico medico = medicoRepository.findByUsuarioLogin(login)
                    .orElseThrow(() -> new RuntimeException("Médico não encontrado."));
            return ResponseEntity.ok(consultaService.listarPorMedicoId(medico.getId()));
        }

        return ResponseEntity.ok(consultaService.listarTodasProjetadas());
    }

    @PostMapping
    public ResponseEntity<ConsultaDTO> criar(
            @Valid @RequestBody ConsultaCreateRequest req,
            @RequestHeader(value = "X-Perfil", required = false) String perfil) {

        if (perfil == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        if ("MEDICO".equalsIgnoreCase(perfil)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        ConsultaDTO criado = consultaService.criarConsulta(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ConsultaDTO> atualizar(
            @PathVariable Integer id,
            @Valid @RequestBody ConsultaUpdateRequest req,
            @RequestHeader(value = "X-Perfil", required = false) String perfil) {

        if (perfil == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        ConsultaDTO atualizado = consultaService.atualizarConsulta(id, req);
        return ResponseEntity.ok(atualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(
            @PathVariable Integer id,
            @RequestHeader(value = "X-Perfil", required = false) String perfil) {

        if (perfil == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        if (!"ADMIN".equalsIgnoreCase(perfil)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        consultaService.excluirConsulta(id);
        return ResponseEntity.noContent().build();
    }
}
