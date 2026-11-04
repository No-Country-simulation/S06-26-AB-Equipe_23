package br.com.appbit.appbit.entities;

import br.com.appbit.appbit.config.AesEncryptor;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "dim_candidato", indexes = {
        @Index(name = "idx_regiao", columnList = "regiao_id"),
        @Index(name = "idx_ativo", columnList = "ativo")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(exclude = { "regiao", "candidatoSkills" })
public class CandidatoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "candidato_id")
    private Integer id;

    @NotBlank(message = "O nome é obrigatório")
    @Column(name = "nome", nullable = false, length = 768)
    @Convert(converter = AesEncryptor.class)
    private String nome;

    @Column(name = "cargo_alvo")
    private String cargo;

    @NotBlank(message = "O nivel é obrigatório")
    @Column(name = "nivel", nullable = false)
    private String nivel;

    @Column(name = "cluster_residencia")
    private String cluster;

    @Column(name = "cep")
    private String cep;

    @Column(name = "lon", precision = 12, scale = 6)
    private BigDecimal lon;

    @Column(name = "lat", precision = 12, scale = 6)
    private BigDecimal lat;

    @Column(name = "municipio_residencia")
    private String municipio;

    @Column(name = "grupo_subrepresentado")
    private String grupo;

    @Column(name = "badge_diversidade")
    private String diversidade;

    @Column(name = "disponibilidade")
    private String modeloTrabalhoPreferido;

    @Column(name = "anos_experiencia")
    private Integer anosExperiencia;

    @Column(name = "email", length = 768)
    @Convert(converter = AesEncryptor.class)
    private String email;

    @Column(name = "telefone", length = 768)
    @Convert(converter = AesEncryptor.class)
    private String telefone;

    @Column(name = "cpf", length = 768)
    @Convert(converter = AesEncryptor.class)
    private String cpf;

    @Column(name = "linkedin", length = 768)
    @Convert(converter = AesEncryptor.class)
    private String linkedin;

    @Column(name = "consentimento_lgpd")
    private Boolean consentimentoLgpd;

    @NotNull(message = "O status é obrigatório")
    @Column(nullable = false)
    private Boolean ativo;

    @Column(name = "anonimizado", nullable = false)
    private boolean anonimizado;

    @ManyToOne
    @JoinColumn(name = "regiao_id")
    private RegiaoEntity regiao;

    @OneToMany(mappedBy = "candidato", fetch = FetchType.LAZY)
    private List<CandidatoSkillEntity> candidatoSkills = new ArrayList<>();
}
