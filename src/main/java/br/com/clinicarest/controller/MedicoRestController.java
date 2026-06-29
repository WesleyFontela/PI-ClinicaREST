package br.com.clinicarest.controller;

import br.com.clinicarest.model.Medico;
import br.com.clinicarest.repository.MedicoRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/medicos")
public class MedicoRestController {

    private final MedicoRepository medicoRepository;

    public MedicoRestController(MedicoRepository medicoRepository) {
        this.medicoRepository = medicoRepository;
    }

    @GetMapping
    public ResponseEntity<?> listar(@RequestHeader(value = "X-Perfil", required = false) String perfil) {
        if (!perfilValido(perfil)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Usuário não autenticado.");
        }

        if (!acessoPermitidoParaLeitura(perfil)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Sem permissão para listar médicos.");
        }

        List<Medico> lista = medicoRepository.findAll();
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
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Sem permissão para visualizar médicos.");
        }

        return medicoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> cadastrar(
            @Valid @RequestBody Medico medico,
            @RequestHeader(value = "X-Perfil", required = false) String perfil) {

        if (!perfilValido(perfil)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Usuário não autenticado.");
        }

        if (!acessoPermitidoParaCadastroEdicao(perfil)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Sem permissão para cadastrar médicos.");
        }

        Medico salvo = medicoRepository.save(medico);
        return new ResponseEntity<>(salvo, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(
            @PathVariable Integer id,
            @Valid @RequestBody Medico novo,
            @RequestHeader(value = "X-Perfil", required = false) String perfil) {

        if (!perfilValido(perfil)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Usuário não autenticado.");
        }

        if (!acessoPermitidoParaCadastroEdicao(perfil)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Sem permissão para editar médicos.");
        }

        return medicoRepository.findById(id)
                .map(m -> {
                    m.setNome(novo.getNome());
                    m.setEspecialidade(novo.getEspecialidade());
                    m.setCrm(novo.getCrm());
                    return ResponseEntity.ok(medicoRepository.save(m));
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
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Somente o administrador pode excluir médicos.");
        }

        if (!medicoRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        medicoRepository.deleteById(id);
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
