package br.com.clinicarest.dto;

import br.com.clinicarest.enums.StatusConsulta;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ConsultaUpdateRequest {

    @NotNull(message = "pacienteId é obrigatório")
    private Integer pacienteId;

    @NotNull(message = "medicoId é obrigatório")
    private Integer medicoId;

    @NotNull(message = "dataAgendada é obrigatória (YYYY-MM-DD)")
    private String dataAgendada;

    @NotNull(message = "horaAgendada é obrigatória (HH:mm ou HH:mm:ss)")
    private String horaAgendada;

    @NotNull(message = "status é obrigatório")
    private StatusConsulta status;
}
