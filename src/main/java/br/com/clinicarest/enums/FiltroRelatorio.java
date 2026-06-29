package br.com.clinicarest.enums;

import br.com.clinicarest.model.Consulta;
import br.com.clinicarest.model.Medico;
import br.com.clinicarest.model.Paciente;
import br.com.clinicarest.model.Usuario;
import java.time.LocalDate;
import java.util.List;

public enum FiltroRelatorio {
    PACIENTE {
        @Override
        public List<Consulta> executar(List<Consulta> consultas, Usuario usuario, String perfil, Object valor) {
            Paciente paciente = (Paciente) valor;
            return consultas.stream()
                    .filter(c -> c.getPaciente() != null && c.getPaciente().getId() == paciente.getId())
                    .toList();
        }
    },
    MEDICO {
        @Override
        public List<Consulta> executar(List<Consulta> consultas, Usuario usuario, String perfil, Object valor) {
            Medico medico = (Medico) valor;
            return consultas.stream()
                    .filter(c -> c.getMedico() != null && c.getMedico().getId() == medico.getId())
                    .toList();
        }
    },
    STATUS {
        @Override
        public List<Consulta> executar(List<Consulta> consultas, Usuario usuario, String perfil, Object valor) {
            StatusConsulta status = (StatusConsulta) valor;
            return consultas.stream()
                    .filter(c -> c.getStatus() == status)
                    .toList();
        }
    },
    PERIODO {
        @Override
        public List<Consulta> executar(List<Consulta> consultas, Usuario usuario, String perfil, Object valor) {
            LocalDate[] periodo = (LocalDate[]) valor;
            LocalDate inicio = periodo[0];
            LocalDate fim = periodo[1];
            return consultas.stream()
                    .filter(c -> c.getDataAgendada() != null
                    && !c.getDataAgendada().isBefore(inicio)
                    && !c.getDataAgendada().isAfter(fim))
                    .toList();
        }
    },
    TODOS {
        @Override
        public List<Consulta> executar(List<Consulta> consultas, Usuario usuario, String perfil, Object valor) {
            return consultas;
        }
    };

    public abstract List<Consulta> executar(List<Consulta> consultas, Usuario usuario, String perfil, Object valor);
}
