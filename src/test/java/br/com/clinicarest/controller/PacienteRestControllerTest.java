package br.com.clinicarest.controller;

import br.com.clinicarest.model.Paciente;
import br.com.clinicarest.repository.PacienteRepository;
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
public class PacienteRestControllerTest {

    @Mock
    private PacienteRepository pacienteRepository;

    @InjectMocks
    private PacienteRestController controller;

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
    public void deveListarPacientesQuandoAdmin() {

        Mockito.when(pacienteRepository.findAll())
                .thenReturn(new ArrayList<>());

        ResponseEntity<?> resposta = controller.listar("ADMIN");

        assertEquals(HttpStatus.OK, resposta.getStatusCode());

    }

    @Test
    public void deveListarPacientesQuandoRecepcionista() {

        Mockito.when(pacienteRepository.findAll())
                .thenReturn(new ArrayList<>());

        ResponseEntity<?> resposta = controller.listar("RECEPCIONISTA");

        assertEquals(HttpStatus.OK, resposta.getStatusCode());

    }

    @Test
    public void deveBuscarPacientePorId() {

        Paciente paciente = new Paciente();

        paciente.setId(1);
        paciente.setNome("João");

        Mockito.when(pacienteRepository.findById(1))
                .thenReturn(Optional.of(paciente));

        ResponseEntity<?> resposta
                = controller.buscar(1, "ADMIN");

        assertEquals(HttpStatus.OK, resposta.getStatusCode());

    }

    @Test
    public void deveRetornar404QuandoPacienteNaoExiste() {

        Mockito.when(pacienteRepository.findById(99))
                .thenReturn(Optional.empty());

        ResponseEntity<?> resposta
                = controller.buscar(99, "ADMIN");

        assertEquals(HttpStatus.NOT_FOUND, resposta.getStatusCode());

    }

    @Test
    public void deveCadastrarPacienteQuandoAdmin() {

        Paciente paciente = new Paciente();

        paciente.setNome("Maria");
        paciente.setCpf("123");
        paciente.setTelefone("99999");

        Mockito.when(pacienteRepository.save(Mockito.any(Paciente.class)))
                .thenReturn(paciente);

        ResponseEntity<?> resposta
                = controller.cadastrar(paciente, "ADMIN");

        assertEquals(HttpStatus.CREATED, resposta.getStatusCode());

    }

    @Test
    public void deveImpedirCadastroQuandoMedico() {

        Paciente paciente = new Paciente();

        ResponseEntity<?> resposta
                = controller.cadastrar(paciente, "MEDICO");

        assertEquals(HttpStatus.FORBIDDEN, resposta.getStatusCode());

    }

    @Test
    public void deveExcluirPacienteQuandoAdmin() {

        Mockito.when(pacienteRepository.existsById(1))
                .thenReturn(true);

        ResponseEntity<?> resposta
                = controller.excluir(1, "ADMIN");

        assertEquals(HttpStatus.NO_CONTENT, resposta.getStatusCode());

    }

    @Test
    public void deveImpedirExclusaoQuandoRecepcionista() {

        ResponseEntity<?> resposta
                = controller.excluir(1, "RECEPCIONISTA");

        assertEquals(HttpStatus.FORBIDDEN, resposta.getStatusCode());

    }

}
