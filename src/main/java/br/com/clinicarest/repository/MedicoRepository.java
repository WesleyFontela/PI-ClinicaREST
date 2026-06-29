package br.com.clinicarest.repository;

import br.com.clinicarest.model.Medico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository
public interface MedicoRepository extends JpaRepository<Medico, Integer> {

    @Query("select m from Medico m join m.usuario u where u.login = :login")
    Optional<Medico> findByUsuarioLogin(@Param("login") String login);
}
