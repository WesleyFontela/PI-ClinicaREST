package br.com.clinicarest.service;

import br.com.clinicarest.dto.ConsultaCreateRequest;
import br.com.clinicarest.dto.ConsultaDTO;
import br.com.clinicarest.dto.ConsultaUpdateRequest;
import br.com.clinicarest.enums.StatusConsulta;
import br.com.clinicarest.model.Consulta;
import br.com.clinicarest.model.Medico;
import br.com.clinicarest.model.Paciente;
import br.com.clinicarest.repository.ConsultaRepository;
import br.com.clinicarest.repository.MedicoRepository;
import br.com.clinicarest.repository.PacienteRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.web.server.ResponseStatusException;

@RunWith(MockitoJUnitRunner.class)
public class ConsultaServiceTest {

    @Mock
    private ConsultaRepository consultaRepository;

    @Mock
    private PacienteRepository pacienteRepository;

    @Mock
    private MedicoRepository medicoRepository;

    @InjectMocks
    private ConsultaService consultaService;

    @Test
    public void deveListarTodasConsultasProjetadas() {
        Mockito.when(consultaRepository.findAllProjected())
                .thenReturn(new ArrayList<>());

        assertNotNull(consultaService.listarTodasProjetadas());
    }

    @Test
    public void deveListarConsultasPorMedico() {
        Mockito.when(consultaRepository.findByMedicoIdProjected(1))
                .thenReturn(new ArrayList<>());

        assertNotNull(consultaService.listarPorMedicoId(1));
    }

    @Test
    public void deveCriarConsultaComStatusAgendada() {
        Paciente paciente = new Paciente();
        paciente.setId(1);
        paciente.setNome("João Silva");

        Medico medico = new Medico();
        medico.setId(1);
        medico.setNome("Dra. Ana");
        medico.setEspecialidade("Pediatria");
        medico.setCrm("CRM456");

        ConsultaCreateRequest req = new ConsultaCreateRequest();
        req.setPacienteId(1);
        req.setMedicoId(1);
        req.setDataAgendada("2025-11-25");
        req.setHoraAgendada("10:00");
        req.setStatus(StatusConsulta.AGENDADA);

        Mockito.when(pacienteRepository.findById(1))
                .thenReturn(Optional.of(paciente));

        Mockito.when(medicoRepository.findById(1))
                .thenReturn(Optional.of(medico));

        Mockito.when(consultaRepository.existsByMedico_IdAndDataAgendadaAndHoraAgendada(
                1, LocalDate.of(2025, 11, 25), LocalTime.of(10, 0)))
                .thenReturn(false);

        Mockito.when(consultaRepository.save(Mockito.any(Consulta.class)))
                .thenAnswer(invocation -> {
                    Consulta c = invocation.getArgument(0);
                    c.setId(1);
                    return c;
                });

        ConsultaDTO dto = consultaService.criarConsulta(req);

        assertNotNull(dto);
        assertEquals(Integer.valueOf(1), dto.getPacienteId());
        assertEquals(Integer.valueOf(1), dto.getMedicoId());
        assertEquals(StatusConsulta.AGENDADA, dto.getStatus());
        assertEquals(LocalDate.of(2025, 11, 25), dto.getDataAgendada());
        assertEquals(LocalTime.of(10, 0), dto.getHoraAgendada());
    }

    @Test(expected = ResponseStatusException.class)
    public void deveLancarErroQuandoPacienteNaoExiste() {
        ConsultaCreateRequest req = new ConsultaCreateRequest();
        req.setPacienteId(99);
        req.setMedicoId(1);
        req.setDataAgendada("2025-11-25");
        req.setHoraAgendada("10:00");
        req.setStatus(StatusConsulta.AGENDADA);

        Mockito.when(pacienteRepository.findById(99))
                .thenReturn(Optional.empty());

        consultaService.criarConsulta(req);
    }

    @Test(expected = ResponseStatusException.class)
    public void deveLancarErroQuandoHorarioJaEstiverOcupado() {
        Paciente paciente = new Paciente();
        paciente.setId(1);

        Medico medico = new Medico();
        medico.setId(1);

        ConsultaCreateRequest req = new ConsultaCreateRequest();
        req.setPacienteId(1);
        req.setMedicoId(1);
        req.setDataAgendada("2025-11-25");
        req.setHoraAgendada("10:00");
        req.setStatus(StatusConsulta.AGENDADA);

        Mockito.when(pacienteRepository.findById(1))
                .thenReturn(Optional.of(paciente));

        Mockito.when(medicoRepository.findById(1))
                .thenReturn(Optional.of(medico));

        Mockito.when(consultaRepository.existsByMedico_IdAndDataAgendadaAndHoraAgendada(
                1, LocalDate.of(2025, 11, 25), LocalTime.of(10, 0)))
                .thenReturn(true);

        consultaService.criarConsulta(req);
    }

    @Test
    public void deveAtualizarConsulta() {
        Paciente paciente = new Paciente();
        paciente.setId(1);
        paciente.setNome("João Silva");

        Medico medico = new Medico();
        medico.setId(1);
        medico.setNome("Dra. Ana");
        medico.setEspecialidade("Pediatria");
        medico.setCrm("CRM456");

        Consulta existente = new Consulta();
        existente.setId(1);
        existente.setPaciente(paciente);
        existente.setMedico(medico);
        existente.setDataAgendada(LocalDate.of(2025, 11, 25));
        existente.setHoraAgendada(LocalTime.of(10, 0));
        existente.setStatus(StatusConsulta.AGENDADA);

        ConsultaUpdateRequest req = new ConsultaUpdateRequest();
        req.setPacienteId(1);
        req.setMedicoId(1);
        req.setDataAgendada("2025-11-25");
        req.setHoraAgendada("10:00");
        req.setStatus(StatusConsulta.REALIZADA);

        Mockito.when(consultaRepository.findById(1))
                .thenReturn(Optional.of(existente));

        Mockito.when(pacienteRepository.findById(1))
                .thenReturn(Optional.of(paciente));

        Mockito.when(medicoRepository.findById(1))
                .thenReturn(Optional.of(medico));

        Mockito.when(consultaRepository.existsByMedicoAndDataHoraExcludingId(
                1, LocalDate.of(2025, 11, 25), LocalTime.of(10, 0), 1))
                .thenReturn(false);

        Mockito.when(consultaRepository.save(Mockito.any(Consulta.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ConsultaDTO dto = consultaService.atualizarConsulta(1, req);

        assertNotNull(dto);
        assertEquals(StatusConsulta.REALIZADA, dto.getStatus());
    }

    @Test(expected = ResponseStatusException.class)
    public void deveLancarErroQuandoConsultaNaoExisteNaAtualizacao() {
        ConsultaUpdateRequest req = new ConsultaUpdateRequest();
        req.setPacienteId(1);
        req.setMedicoId(1);
        req.setDataAgendada("2025-11-25");
        req.setHoraAgendada("10:00");
        req.setStatus(StatusConsulta.REALIZADA);

        Mockito.when(consultaRepository.findById(1))
                .thenReturn(Optional.empty());

        consultaService.atualizarConsulta(1, req);
    }

    @Test
    public void deveExcluirConsulta() {
        Mockito.when(consultaRepository.existsById(1))
                .thenReturn(true);

        consultaService.excluirConsulta(1);

        Mockito.verify(consultaRepository).deleteById(1);
    }

    @Test(expected = ResponseStatusException.class)
    public void deveLancarErroAoExcluirConsultaInexistente() {
        Mockito.when(consultaRepository.existsById(99))
                .thenReturn(false);

        consultaService.excluirConsulta(99);
    }
}
