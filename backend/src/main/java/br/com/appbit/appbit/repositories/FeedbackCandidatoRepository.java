package br.com.appbit.appbit.repositories;

import br.com.appbit.appbit.entities.FeedbackCandidatoEntity;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FeedbackCandidatoRepository extends JpaRepository<FeedbackCandidatoEntity, Long> {

    List<FeedbackCandidatoEntity> findByEmpresaIdAndVagaId(String empresaId, Integer vagaId);

    List<FeedbackCandidatoEntity> findByEmpresaId(String empresaId);

    Optional<FeedbackCandidatoEntity> findFirstByEmpresaIdAndCandidatoIdOrderByCriadoEmDesc(String empresaId, String candidatoId);

    @Modifying
    @Query("""
            UPDATE FeedbackCandidatoEntity f
            SET f.candidatoId = :anonymousId,
                f.motivoRejeicao = null,
                f.anotacoesInternas = null
            WHERE f.candidatoId = :candidateId
            """)
    int anonymizeCandidateHistory(
            @Param("candidateId") String candidateId,
            @Param("anonymousId") String anonymousId);
}
