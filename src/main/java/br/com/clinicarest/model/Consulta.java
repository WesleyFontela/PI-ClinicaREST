package br.com.clinicarest.model;

import br.com.clinicarest.enums.StatusConsulta;
import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "consulta",
        uniqueConstraints = @UniqueConstraint(columnNames = {"medico_id", "data_agendada", "hora_agendada"}))
@Getter
@Setter
@NoArgsConstructor
public class Consulta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "paciente_id", nullable = false)
    @JsonBackReference("paciente-consultas")
    private Paciente paciente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medico_id", nullable = false)
    @JsonBackReference("medico-consultas")
    private Medico medico;

    @Column(name = "data_agendada", nullable = false)
    private LocalDate dataAgendada;

    @Column(name = "hora_agendada", nullable = false)
    private LocalTime horaAgendada;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusConsulta status;
}
