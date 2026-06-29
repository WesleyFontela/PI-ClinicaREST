package br.com.clinicarest.repository;

import br.com.clinicarest.dto.ConsultaDTO;
import br.com.clinicarest.model.Consulta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface ConsultaRepository extends JpaRepository<Consulta, Integer> {

    @Query("select new br.com.clinicarest.dto.ConsultaDTO("
            + "c.id, p.id, p.nome, m.id, m.nome, c.dataAgendada, c.horaAgendada, c.status) "
            + "from Consulta c "
            + "left join c.paciente p "
            + "left join c.medico m "
            + "order by c.dataAgendada, c.horaAgendada")
    List<ConsultaDTO> findAllProjected();

    @Query("select new br.com.clinicarest.dto.ConsultaDTO("
            + "c.id, p.id, p.nome, m.id, m.nome, c.dataAgendada, c.horaAgendada, c.status) "
            + "from Consulta c "
            + "left join c.paciente p "
            + "left join c.medico m "
            + "where m.id = :medicoId "
            + "order by c.dataAgendada, c.horaAgendada")
    List<ConsultaDTO> findByMedicoIdProjected(@Param("medicoId") Integer medicoId);

    boolean existsByMedico_IdAndDataAgendadaAndHoraAgendada(Integer medicoId, LocalDate dataAgendada, LocalTime horaAgendada);

    @Query("select case when count(c) > 0 then true else false end from Consulta c "
            + "where c.medico.id = :medicoId and c.dataAgendada = :data and c.horaAgendada = :hora and c.id <> :ignoreId")
    boolean existsByMedicoAndDataHoraExcludingId(@Param("medicoId") Integer medicoId,
            @Param("data") LocalDate data,
            @Param("hora") LocalTime hora,
            @Param("ignoreId") Integer ignoreId);
}
