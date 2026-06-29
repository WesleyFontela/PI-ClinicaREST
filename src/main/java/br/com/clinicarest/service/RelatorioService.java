package br.com.clinicarest.service;

import br.com.clinicarest.enums.StatusConsulta;
import br.com.clinicarest.model.Consulta;
import br.com.clinicarest.repository.ConsultaRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RelatorioService {

    private final ConsultaRepository consultaRepository;

    public RelatorioService(ConsultaRepository consultaRepository) {
        this.consultaRepository = consultaRepository;
    }

    public List<Consulta> filtrarPorStatus(StatusConsulta status) {
        return consultaRepository.findAll().stream()
                .filter(c -> c.getStatus() == status)
                .collect(Collectors.toList());
    }

    public List<Consulta> filtrarPorPeriodo(LocalDate inicio, LocalDate fim) {
        return consultaRepository.findAll().stream()
                .filter(c -> c.getDataAgendada() != null
                && !c.getDataAgendada().isBefore(inicio)
                && !c.getDataAgendada().isAfter(fim))
                .collect(Collectors.toList());
    }

}
