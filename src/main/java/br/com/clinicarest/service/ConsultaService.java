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
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

@Service
public class ConsultaService {

    private final ConsultaRepository consultaRepository;
    private final PacienteRepository pacienteRepository;
    private final MedicoRepository medicoRepository;

    public ConsultaService(ConsultaRepository consultaRepository,
            PacienteRepository pacienteRepository,
            MedicoRepository medicoRepository) {
        this.consultaRepository = consultaRepository;
        this.pacienteRepository = pacienteRepository;
        this.medicoRepository = medicoRepository;
    }

    public List<ConsultaDTO> listarTodasProjetadas() {
        return consultaRepository.findAllProjected();
    }

    public List<ConsultaDTO> listarPorMedicoId(Integer medicoId) {
        return consultaRepository.findByMedicoIdProjected(medicoId);
    }

    @Transactional
    public ConsultaDTO criarConsulta(ConsultaCreateRequest req) {
        Paciente paciente = buscarPaciente(req.getPacienteId());
        Medico medico = buscarMedico(req.getMedicoId());

        LocalDate data = parseData(req.getDataAgendada());
        LocalTime hora = parseHora(req.getHoraAgendada());

        if (consultaRepository.existsByMedico_IdAndDataAgendadaAndHoraAgendada(
                medico.getId(), data, hora)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Horário já ocupado para este médico");
        }

        Consulta consulta = new Consulta();
        consulta.setPaciente(paciente);
        consulta.setMedico(medico);
        consulta.setDataAgendada(data);
        consulta.setHoraAgendada(hora);
        consulta.setStatus(Optional.ofNullable(req.getStatus())
                .orElse(StatusConsulta.AGENDADA));

        try {
            return toDto(consultaRepository.save(consulta));
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Horário já ocupado para este médico");
        }
    }

    @Transactional
    public ConsultaDTO atualizarConsulta(Integer id, ConsultaUpdateRequest req) {
        Consulta existente = consultaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Consulta não encontrada"));

        Paciente paciente = buscarPaciente(req.getPacienteId());
        Medico medico = buscarMedico(req.getMedicoId());

        LocalDate data = parseData(req.getDataAgendada());
        LocalTime hora = parseHora(req.getHoraAgendada());

        if (consultaRepository.existsByMedicoAndDataHoraExcludingId(
                medico.getId(), data, hora, id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Horário já ocupado para este médico");
        }

        existente.setPaciente(paciente);
        existente.setMedico(medico);
        existente.setDataAgendada(data);
        existente.setHoraAgendada(hora);
        existente.setStatus(req.getStatus());

        try {
            return toDto(consultaRepository.save(existente));
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Horário já ocupado para este médico");
        }
    }

    @Transactional
    public void excluirConsulta(Integer id) {
        if (!consultaRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Consulta não encontrada");
        }
        consultaRepository.deleteById(id);
    }

    private Paciente buscarPaciente(Integer id) {
        return pacienteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Paciente não encontrado"));
    }

    private Medico buscarMedico(Integer id) {
        return medicoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Médico não encontrado"));
    }

    private LocalDate parseData(String dataStr) {
        try {
            return LocalDate.parse(dataStr);
        } catch (DateTimeParseException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Formato de data inválido");
        }
    }

    private LocalTime parseHora(String horaStr) {
        try {
            if (horaStr == null) {
                throw new DateTimeParseException("hora nula", horaStr, 0);
            }
            if (horaStr.length() == 5) {
                return LocalTime.parse(horaStr + ":00");
            }
            return LocalTime.parse(horaStr);
        } catch (DateTimeParseException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Formato de hora inválido");
        }
    }

    private ConsultaDTO toDto(Consulta c) {
        Integer pacienteId = c.getPaciente() != null ? c.getPaciente().getId() : null;
        String pacienteNome = c.getPaciente() != null ? c.getPaciente().getNome() : null;

        Integer medicoId = c.getMedico() != null ? c.getMedico().getId() : null;
        String medicoNome = c.getMedico() != null ? c.getMedico().getNome() : null;

        return new ConsultaDTO(
                c.getId(),
                pacienteId,
                pacienteNome,
                medicoId,
                medicoNome,
                c.getDataAgendada(),
                c.getHoraAgendada(),
                c.getStatus()
        );
    }
}
