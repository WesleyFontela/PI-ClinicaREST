package br.com.clinicarest.controller;

import br.com.clinicarest.model.Paciente;
import br.com.clinicarest.repository.PacienteRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pacientes")
public class PacienteRestController {

    private final PacienteRepository pacienteRepository;

    public PacienteRestController(PacienteRepository pacienteRepository) {
        this.pacienteRepository = pacienteRepository;
    }

    @GetMapping
    public ResponseEntity<?> listar(@RequestHeader(value = "X-Perfil", required = false) String perfil) {
        if (!perfilValido(perfil)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Usuário não autenticado.");
        }

        if (!acessoPermitidoParaLeitura(perfil)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Sem permissão para listar pacientes.");
        }

        List<Paciente> lista = pacienteRepository.findAll();
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscar(
            @PathVariable Integer id,
            @RequestHeader(value = "X-Perfil", required = false) String perfil) {

        if (!perfilValido(perfil)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Usuário não autenticado.");
        }

        if (!acessoPermitidoParaLeitura(perfil)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Sem permissão para visualizar pacientes.");
        }

        return pacienteRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> cadastrar(
            @Valid @RequestBody Paciente paciente,
            @RequestHeader(value = "X-Perfil", required = false) String perfil) {

        if (!perfilValido(perfil)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Usuário não autenticado.");
        }

        if (!acessoPermitidoParaCadastroEdicao(perfil)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Sem permissão para cadastrar pacientes.");
        }

        Paciente salvo = pacienteRepository.save(paciente);
        return new ResponseEntity<>(salvo, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(
            @PathVariable Integer id,
            @Valid @RequestBody Paciente novo,
            @RequestHeader(value = "X-Perfil", required = false) String perfil) {

        if (!perfilValido(perfil)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Usuário não autenticado.");
        }

        if (!acessoPermitidoParaCadastroEdicao(perfil)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Sem permissão para editar pacientes.");
        }

        return pacienteRepository.findById(id)
                .map(p -> {
                    p.setNome(novo.getNome());
                    p.setCpf(novo.getCpf());
                    p.setTelefone(novo.getTelefone());
                    return ResponseEntity.ok(pacienteRepository.save(p));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> excluir(
            @PathVariable Integer id,
            @RequestHeader(value = "X-Perfil", required = false) String perfil) {

        if (!perfilValido(perfil)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Usuário não autenticado.");
        }

        if (!"ADMIN".equalsIgnoreCase(perfil)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Somente o administrador pode excluir pacientes.");
        }

        if (!pacienteRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        pacienteRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private boolean perfilValido(String perfil) {
        return perfil != null && !perfil.isBlank();
    }

    private boolean acessoPermitidoParaLeitura(String perfil) {
        return "ADMIN".equalsIgnoreCase(perfil) || "RECEPCIONISTA".equalsIgnoreCase(perfil);
    }

    private boolean acessoPermitidoParaCadastroEdicao(String perfil) {
        return "ADMIN".equalsIgnoreCase(perfil) || "RECEPCIONISTA".equalsIgnoreCase(perfil);
    }
}
