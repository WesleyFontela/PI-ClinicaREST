package br.com.clinicarest.service;

import br.com.clinicarest.enums.StatusConsulta;
import br.com.clinicarest.model.Consulta;
import br.com.clinicarest.model.Medico;
import br.com.clinicarest.model.Paciente;
import br.com.clinicarest.repository.ConsultaRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class RelatorioServiceTest {

    @Mock
    private ConsultaRepository consultaRepository;

    @InjectMocks
    private RelatorioService relatorioService;

    @Test
    public void deveFiltrarConsultasPorStatus() {
        Paciente paciente = new Paciente();
        paciente.setId(1);
        paciente.setNome("João Silva");

        Medico medico = new Medico();
        medico.setId(1);
        medico.setNome("Dra. Ana");
        medico.setEspecialidade("Pediatria");
        medico.setCrm("CRM456");

        Consulta consulta1 = new Consulta();
        consulta1.setId(1);
        consulta1.setPaciente(paciente);
        consulta1.setMedico(medico);
        consulta1.setDataAgendada(LocalDate.of(2025, 11, 25));
        consulta1.setHoraAgendada(LocalTime.of(10, 0));
        consulta1.setStatus(StatusConsulta.AGENDADA);

        Consulta consulta2 = new Consulta();
        consulta2.setId(2);
        consulta2.setPaciente(paciente);
        consulta2.setMedico(medico);
        consulta2.setDataAgendada(LocalDate.of(2025, 11, 26));
        consulta2.setHoraAgendada(LocalTime.of(11, 0));
        consulta2.setStatus(StatusConsulta.REALIZADA);

        List<Consulta> lista = new ArrayList<>();
        lista.add(consulta1);
        lista.add(consulta2);

        Mockito.when(consultaRepository.findAll())
                .thenReturn(lista);

        List<Consulta> filtradas = relatorioService.filtrarPorStatus(StatusConsulta.AGENDADA);

        assertNotNull(filtradas);
        assertEquals(1, filtradas.size());
        assertEquals(StatusConsulta.AGENDADA, filtradas.get(0).getStatus());
    }

    @Test
    public void deveFiltrarConsultasPorPeriodo() {
        Paciente paciente = new Paciente();
        paciente.setId(1);
        paciente.setNome("João Silva");

        Medico medico = new Medico();
        medico.setId(1);
        medico.setNome("Dra. Ana");
        medico.setEspecialidade("Pediatria");
        medico.setCrm("CRM456");

        Consulta consulta1 = new Consulta();
        consulta1.setId(1);
        consulta1.setPaciente(paciente);
        consulta1.setMedico(medico);
        consulta1.setDataAgendada(LocalDate.of(2025, 11, 25));
        consulta1.setHoraAgendada(LocalTime.of(10, 0));
        consulta1.setStatus(StatusConsulta.AGENDADA);

        Consulta consulta2 = new Consulta();
        consulta2.setId(2);
        consulta2.setPaciente(paciente);
        consulta2.setMedico(medico);
        consulta2.setDataAgendada(LocalDate.of(2025, 11, 30));
        consulta2.setHoraAgendada(LocalTime.of(11, 0));
        consulta2.setStatus(StatusConsulta.REALIZADA);

        List<Consulta> lista = new ArrayList<>();
        lista.add(consulta1);
        lista.add(consulta2);

        Mockito.when(consultaRepository.findAll())
                .thenReturn(lista);

        List<Consulta> filtradas = relatorioService.filtrarPorPeriodo(
                LocalDate.of(2025, 11, 24),
                LocalDate.of(2025, 11, 26)
        );

        assertNotNull(filtradas);
        assertEquals(1, filtradas.size());
        assertEquals(LocalDate.of(2025, 11, 25), filtradas.get(0).getDataAgendada());
    }

    @Test
    public void deveRetornarListaVaziaQuandoNaoHouverCorrespondenciaNoStatus() {
        List<Consulta> lista = new ArrayList<>();

        Mockito.when(consultaRepository.findAll())
                .thenReturn(lista);

        List<Consulta> filtradas = relatorioService.filtrarPorStatus(StatusConsulta.CANCELADA);

        assertNotNull(filtradas);
        assertTrue(filtradas.isEmpty());
    }

    @Test
    public void deveRetornarListaVaziaQuandoNaoHouverCorrespondenciaNoPeriodo() {
        List<Consulta> lista = new ArrayList<>();

        Mockito.when(consultaRepository.findAll())
                .thenReturn(lista);

        List<Consulta> filtradas = relatorioService.filtrarPorPeriodo(
                LocalDate.of(2025, 11, 1),
                LocalDate.of(2025, 11, 10)
        );

        assertNotNull(filtradas);
        assertTrue(filtradas.isEmpty());
    }
}
