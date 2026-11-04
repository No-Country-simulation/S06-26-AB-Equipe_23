package br.com.appbit.appbit.services;

import br.com.appbit.appbit.dtos.CandidatoAccountRegistrationRequestDTO;
import br.com.appbit.appbit.dtos.CandidatoCreateDTO;
import br.com.appbit.appbit.dtos.CandidatoSkillCreateDTO;
import br.com.appbit.appbit.dtos.CandidatoUpdateDTO;
import br.com.appbit.appbit.dtos.CandidatoPerfilUpdateDTO;
import br.com.appbit.appbit.dtos.LoginRequestDTO;
import br.com.appbit.appbit.dtos.LoginResponseDTO;
import br.com.appbit.appbit.entities.CandidatoEntity;
import br.com.appbit.appbit.entities.FeedbackCandidatoEntity;
import br.com.appbit.appbit.repositories.CandidatoRepository;
import br.com.appbit.appbit.repositories.CandidatoSkillRepository;
import br.com.appbit.appbit.repositories.FeedbackCandidatoRepository;
import br.com.appbit.appbit.repositories.RegiaoRepository;
import br.com.appbit.appbit.repositories.SkillRepository;
import br.com.appbit.appbit.repositories.UsuarioRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;

@SpringBootTest
@ActiveProfiles("test")
class CandidatoAccountServiceTest {

    @Autowired
    private CandidatoAccountService candidatoAccountService;

    @Autowired
    private AuthService authService;

    @Autowired
    private RegiaoRepository regiaoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private CandidatoRepository candidatoRepository;

    @Autowired
    private CandidatoSkillRepository candidatoSkillRepository;

    @Autowired
    private FeedbackCandidatoRepository feedbackCandidatoRepository;

    @Autowired
    private CandidatoService candidatoService;

    @Autowired
    private CandidatoSkillService candidatoSkillService;

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void candidateCanRegisterLogInAndManageOnlyTheirOwnProfile() throws Exception {
        String email = "novo-candidato-" + System.nanoTime() + "@exemplo.com";
        String password = "SenhaCandidato123";
        Integer regionId = regiaoRepository.findAll().get(0).getId();
        CandidatoCreateDTO profile = candidateProfile(email, regionId);

        LoginResponseDTO registered = candidatoAccountService.registrar(
                new CandidatoAccountRegistrationRequestDTO(profile, password, password));

        assertEquals("CANDIDATO", registered.tipoUsuario());
        assertTrue(registered.candidatoId() != null);
        assertTrue(passwordEncoder.matches(
                password,
                usuarioRepository.findByEmailIgnoreCase(email).orElseThrow().getSenhaHash()));

        LoginResponseDTO loggedIn = authService.login(new LoginRequestDTO(email, password));
        assertEquals("CANDIDATO", loggedIn.tipoUsuario());
        assertEquals(registered.candidatoId(), loggedIn.candidatoId());

        assertEquals(email, candidatoAccountService.buscarMeuPerfil(email).email());
        var updated = candidatoAccountService.atualizarMeuPerfil(
                email,
                new CandidatoPerfilUpdateDTO(
                        "Pessoa Candidata Atualizada",
                        "Analista de Dados",
                        "Sênior",
                        3,
                        "Remoto",
                        regionId,
                        "11999999999",
                        "https://linkedin.com/in/candidato",
                        null,
                        null,
                        List.of("Python", "SQL")
                )
        );
        assertEquals("Pessoa Candidata Atualizada", updated.nome());
        assertEquals(List.of("Python", "SQL"), updated.skills());

        mockMvc.perform(get("/candidato/me")
                        .header("Authorization", "Bearer " + registered.token()))
                .andExpect(status().isOk());
        mockMvc.perform(get("/candidatos")
                        .header("Authorization", "Bearer " + registered.token()))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/vagas")
                        .header("Authorization", "Bearer " + registered.token()))
                .andExpect(status().isForbidden());

        LoginResponseDTO recruiter = authService.login(
                new LoginRequestDTO("recrutador@appbit.com.br", "Recrutador@Bit2026!"));
        mockMvc.perform(get("/candidato/me")
                        .header("Authorization", "Bearer " + recruiter.token()))
                .andExpect(status().isForbidden());
    }

    @Test
    void candidateRegistrationEndpointIsPublicAndReturnsCandidateRole() throws Exception {
        String email = "novo-cadastro-http-" + System.nanoTime() + "@exemplo.com";
        Integer regionId = regiaoRepository.findAll().get(0).getId();
        var request = new CandidatoAccountRegistrationRequestDTO(
                candidateProfile(email, regionId),
                "SenhaCandidato123",
                "SenhaCandidato123"
        );

        mockMvc.perform(post("/cadastro-candidato")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipo_usuario").value("CANDIDATO"))
                .andExpect(jsonPath("$.candidato_id").isNumber());
    }

    @Test
    void candidateRegistrationRejectsDuplicateEmailAndMismatchedPasswords() {
        String email = "candidato-duplicado-" + System.nanoTime() + "@exemplo.com";
        Integer regionId = regiaoRepository.findAll().get(0).getId();
        CandidatoCreateDTO profile = candidateProfile(email, regionId);
        candidatoAccountService.registrar(
                new CandidatoAccountRegistrationRequestDTO(profile, "SenhaCandidato123", "SenhaCandidato123"));

        ResponseStatusException duplicate = assertThrows(
                ResponseStatusException.class,
                () -> candidatoAccountService.registrar(
                        new CandidatoAccountRegistrationRequestDTO(
                                profile, "OutraSenha123", "OutraSenha123")));
        assertEquals(409, duplicate.getStatusCode().value());

        ResponseStatusException mismatch = assertThrows(
                ResponseStatusException.class,
                () -> candidatoAccountService.registrar(
                        new CandidatoAccountRegistrationRequestDTO(
                                candidateProfile("novo-" + System.nanoTime() + "@exemplo.com", regionId),
                                "SenhaCandidato123",
                                "SenhaDiferente123")));
        assertEquals(400, mismatch.getStatusCode().value());
    }

    @Test
    void candidateCanAnonymizeTheirAccountAndHistoricalFeedback() throws Exception {
        String email = "anonimizar-" + System.nanoTime() + "@exemplo.com";
        Integer regionId = regiaoRepository.findAll().get(0).getId();
        LoginResponseDTO account = candidatoAccountService.registrar(
                new CandidatoAccountRegistrationRequestDTO(
                        candidateProfile(email, regionId),
                        "SenhaCandidato123",
                        "SenhaCandidato123"));
        Long accountId = usuarioRepository.findByEmail(email).orElseThrow().getId();
        Integer candidateId = account.candidatoId();
        String candidateAlias = String.format(java.util.Locale.ROOT, "cand_%03d", candidateId);
        feedbackCandidatoRepository.save(FeedbackCandidatoEntity.builder()
                .empresaId("empresa-anonimizacao")
                .candidatoId(candidateAlias)
                .decisao("REPROVADO")
                .motivoRejeicao("FIT_TECNICO")
                .anotacoesInternas("Informação que não deve permanecer identificável")
                .build());

        mockMvc.perform(delete("/candidato/me")
                        .header("Authorization", "Bearer " + account.token()))
                .andExpect(status().isNoContent());

        CandidatoEntity anonymized = candidatoRepository.findById(candidateId).orElseThrow();
        assertFalse(anonymized.getAtivo());
        assertTrue(anonymized.isAnonimizado());
        assertFalse(anonymized.getConsentimentoLgpd());
        assertEquals("Perfil anonimizado", anonymized.getNome());
        assertNull(anonymized.getEmail());
        assertNull(anonymized.getTelefone());
        assertNull(anonymized.getCpf());
        assertNull(anonymized.getLinkedin());
        assertNull(anonymized.getRegiao());
        assertTrue(candidatoSkillRepository.findSkillsByCandidate(candidateId).isEmpty());

        var historicalFeedback = feedbackCandidatoRepository.findByEmpresaId("empresa-anonimizacao");
        assertEquals(1, historicalFeedback.size());
        assertEquals("ANONIMIZADO", historicalFeedback.get(0).getCandidatoId());
        assertNull(historicalFeedback.get(0).getMotivoRejeicao());
        assertNull(historicalFeedback.get(0).getAnotacoesInternas());

        var disabledAccount = usuarioRepository.findById(accountId).orElseThrow();
        assertFalse(disabledAccount.getAtivo());
        assertFalse(disabledAccount.getEmail().equals(email));
        mockMvc.perform(get("/candidato/me")
                        .header("Authorization", "Bearer " + account.token()))
                .andExpect(status().isForbidden());

        LoginResponseDTO recruiter = authService.login(
                new LoginRequestDTO("recrutador@appbit.com.br", "Recrutador@Bit2026!"));
        assertEquals(410, assertThrows(ResponseStatusException.class,
                () -> candidatoService.updateCandidatoById(
                        new CandidatoUpdateDTO(
                                "Perfil reidentificado", null, "Sênior", null, null, null,
                                null, null, null, null, null, true, regionId),
                        candidateId)).getStatusCode().value());
        Integer skillId = skillRepository.findAll().get(0).getId();
        assertEquals(410, assertThrows(ResponseStatusException.class,
                () -> candidatoSkillService.createCandidatoSkill(
                        new CandidatoSkillCreateDTO(candidateId, skillId, "Avançado")))
                .getStatusCode().value());
        mockMvc.perform(post("/match/aprovar-candidato")
                        .header("Authorization", "Bearer " + recruiter.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"candidato_id\":\"" + candidateAlias
                                + "\",\"empresa_id\":\"empresa-anonimizacao\"}"))
                .andExpect(status().isNotFound());
    }

    private CandidatoCreateDTO candidateProfile(String email, Integer regionId) {
        return new CandidatoCreateDTO(
                "Pessoa Candidata Teste",
                "Desenvolvedora de Software",
                "Pleno",
                null,
                "Florianópolis",
                null,
                null,
                null,
                null,
                null,
                "Híbrido",
                true,
                regionId
        ).withEmail(email);
    }
}
