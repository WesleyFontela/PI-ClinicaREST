package br.com.clinicarest.controller;

import br.com.clinicarest.model.Medico;
import br.com.clinicarest.repository.MedicoRepository;
import java.util.ArrayList;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@RunWith(MockitoJUnitRunner.class)
public class MedicoRestControllerTest {

    @Mock
    private MedicoRepository medicoRepository;

    @InjectMocks
    private MedicoRestController controller;

    @Test
    public void deveRetornar401QuandoPerfilNaoInformado() {
        ResponseEntity<?> resposta = controller.listar(null);
        assertEquals(HttpStatus.UNAUTHORIZED, resposta.getStatusCode());
    }

    @Test
    public void deveRetornar403QuandoPerfilMedico() {
        ResponseEntity<?> resposta = controller.listar("MEDICO");
        assertEquals(HttpStatus.FORBIDDEN, resposta.getStatusCode());
    }

    @Test
    public void deveListarMedicosQuandoAdmin() {
        Mockito.when(medicoRepository.findAll())
                .thenReturn(new ArrayList<>());

        ResponseEntity<?> resposta = controller.listar("ADMIN");

        assertEquals(HttpStatus.OK, resposta.getStatusCode());
    }

    @Test
    public void deveListarMedicosQuandoRecepcionista() {
        Mockito.when(medicoRepository.findAll())
                .thenReturn(new ArrayList<>());

        ResponseEntity<?> resposta = controller.listar("RECEPCIONISTA");

        assertEquals(HttpStatus.OK, resposta.getStatusCode());
    }

    @Test
    public void deveBuscarMedicoPorId() {
        Medico medico = new Medico();
        medico.setId(1);
        medico.setNome("Dra. Ana");
        medico.setEspecialidade("Pediatria");
        medico.setCrm("CRM456");

        Mockito.when(medicoRepository.findById(1))
                .thenReturn(Optional.of(medico));

        ResponseEntity<?> resposta = controller.buscar(1, "ADMIN");

        assertEquals(HttpStatus.OK, resposta.getStatusCode());
    }

    @Test
    public void deveRetornar404QuandoMedicoNaoExiste() {
        Mockito.when(medicoRepository.findById(99))
                .thenReturn(Optional.empty());

        ResponseEntity<?> resposta = controller.buscar(99, "ADMIN");

        assertEquals(HttpStatus.NOT_FOUND, resposta.getStatusCode());
    }

    @Test
    public void deveCadastrarMedicoQuandoAdmin() {
        Medico medico = new Medico();
        medico.setNome("Dra. Ana");
        medico.setEspecialidade("Pediatria");
        medico.setCrm("CRM456");

        Mockito.when(medicoRepository.save(Mockito.any(Medico.class)))
                .thenReturn(medico);

        ResponseEntity<?> resposta = controller.cadastrar(medico, "ADMIN");

        assertEquals(HttpStatus.CREATED, resposta.getStatusCode());
    }

    @Test
    public void deveImpedirCadastroQuandoMedico() {
        Medico medico = new Medico();

        ResponseEntity<?> resposta = controller.cadastrar(medico, "MEDICO");

        assertEquals(HttpStatus.FORBIDDEN, resposta.getStatusCode());
    }

    @Test
    public void deveExcluirMedicoQuandoAdmin() {
        Mockito.when(medicoRepository.existsById(1))
                .thenReturn(true);

        ResponseEntity<?> resposta = controller.excluir(1, "ADMIN");

        assertEquals(HttpStatus.NO_CONTENT, resposta.getStatusCode());
    }

    @Test
    public void deveImpedirExclusaoQuandoRecepcionista() {
        ResponseEntity<?> resposta = controller.excluir(1, "RECEPCIONISTA");

        assertEquals(HttpStatus.FORBIDDEN, resposta.getStatusCode());
    }
}
