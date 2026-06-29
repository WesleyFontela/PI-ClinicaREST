package br.com.clinicarest.controller;

import br.com.clinicarest.dto.ConsultaCreateRequest;
import br.com.clinicarest.dto.ConsultaDTO;
import br.com.clinicarest.dto.ConsultaUpdateRequest;
import br.com.clinicarest.enums.StatusConsulta;
import br.com.clinicarest.model.Medico;
import br.com.clinicarest.repository.MedicoRepository;
import br.com.clinicarest.service.ConsultaService;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@RunWith(MockitoJUnitRunner.class)
public class ConsultaRestControllerTest {

    @Mock
    private ConsultaService consultaService;

    @Mock
    private MedicoRepository medicoRepository;

    @InjectMocks
    private ConsultaRestController controller;

    @Test
    public void deveRetornar401QuandoLoginOuPerfilNaoInformados() {
        ResponseEntity<?> resposta = controller.listar(null, null);
        assertEquals(HttpStatus.UNAUTHORIZED, resposta.getStatusCode());
    }

    @Test
    public void deveListarConsultasQuandoAdmin() {
        Mockito.when(consultaService.listarTodasProjetadas())
                .thenReturn(new ArrayList<>());

        ResponseEntity<?> resposta = controller.listar("admin", "ADMIN");

        assertEquals(HttpStatus.OK, resposta.getStatusCode());
    }

    @Test
    public void deveListarSomenteConsultasDoMedicoQuandoPerfilMedico() {
        Medico medico = new Medico();
        medico.setId(1);
        medico.setNome("Dr. Carlos");

        Mockito.when(medicoRepository.findByUsuarioLogin("medico"))
                .thenReturn(Optional.of(medico));

        Mockito.when(consultaService.listarPorMedicoId(1))
                .thenReturn(new ArrayList<>());

        ResponseEntity<?> resposta = controller.listar("medico", "MEDICO");

        assertEquals(HttpStatus.OK, resposta.getStatusCode());
    }

    @Test
    public void deveRetornar403QuandoMedicoTentarCriarConsulta() {
        ConsultaCreateRequest req = new ConsultaCreateRequest();

        ResponseEntity<?> resposta = controller.criar(req, "MEDICO");

        assertEquals(HttpStatus.FORBIDDEN, resposta.getStatusCode());
    }

    @Test
    public void deveCriarConsultaQuandoAdmin() {
        ConsultaCreateRequest req = new ConsultaCreateRequest();
        req.setPacienteId(1);
        req.setMedicoId(1);
        req.setDataAgendada("2025-11-25");
        req.setHoraAgendada("10:00");
        req.setStatus(StatusConsulta.AGENDADA);

        ConsultaDTO dto = new ConsultaDTO(
                1,
                1,
                "João Silva",
                1,
                "Dra. Ana",
                LocalDate.of(2025, 11, 25),
                LocalTime.of(10, 0),
                StatusConsulta.AGENDADA
        );

        Mockito.when(consultaService.criarConsulta(Mockito.any(ConsultaCreateRequest.class)))
                .thenReturn(dto);

        ResponseEntity<ConsultaDTO> resposta = controller.criar(req, "ADMIN");

        assertEquals(HttpStatus.CREATED, resposta.getStatusCode());
    }

    @Test
    public void deveAtualizarConsultaQuandoPerfilValido() {
        ConsultaUpdateRequest req = new ConsultaUpdateRequest();
        req.setPacienteId(1);
        req.setMedicoId(1);
        req.setDataAgendada("2025-11-25");
        req.setHoraAgendada("10:00");
        req.setStatus(StatusConsulta.REALIZADA);

        ConsultaDTO dto = new ConsultaDTO(
                1,
                1,
                "João Silva",
                1,
                "Dra. Ana",
                LocalDate.of(2025, 11, 25),
                LocalTime.of(10, 0),
                StatusConsulta.REALIZADA
        );

        Mockito.when(consultaService.atualizarConsulta(Mockito.eq(1), Mockito.any(ConsultaUpdateRequest.class)))
                .thenReturn(dto);

        ResponseEntity<ConsultaDTO> resposta = controller.atualizar(1, req, "ADMIN");

        assertEquals(HttpStatus.OK, resposta.getStatusCode());
    }

    @Test
    public void deveRetornar403QuandoRecepcionistaTentarExcluirConsulta() {
        ResponseEntity<Void> resposta = controller.excluir(1, "RECEPCIONISTA");

        assertEquals(HttpStatus.FORBIDDEN, resposta.getStatusCode());
    }

    @Test
    public void deveExcluirConsultaQuandoAdmin() {
        ResponseEntity<Void> resposta = controller.excluir(1, "ADMIN");

        assertEquals(HttpStatus.NO_CONTENT, resposta.getStatusCode());
    }
}
