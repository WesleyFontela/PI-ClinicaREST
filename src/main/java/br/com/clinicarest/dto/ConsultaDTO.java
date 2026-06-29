package br.com.clinicarest.dto;

import br.com.clinicarest.enums.StatusConsulta;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ConsultaDTO {

    private Integer id;
    private Integer pacienteId;
    private String pacienteNome;
    private Integer medicoId;
    private String medicoNome;
    private LocalDate dataAgendada;
    private LocalTime horaAgendada;
    private StatusConsulta status;
}
