package com.sport.fitness;

import com.sport.fitness.domain.ProfilForme;
import com.sport.fitness.domain.StatutForme;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class FitnessApplicationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void devraitEvaluerImcSurentrainementEtRepos() throws Exception {
        ProfilForme p = new ProfilForme("ath-1", "Taha", 74, 180, 7);
        assertThat(p.getImc()).isEqualTo(22.8);
        assertThat(p.getStatut()).isEqualTo(StatutForme.REPOS_RECOMMANDE);

        p.ajusterFatigue(2);
        assertThat(p.getStatut()).isEqualTo(StatutForme.SURENTRAINEMENT);

        p.reposer();
        assertThat(p.getStatut()).isEqualTo(StatutForme.APTE);

        mockMvc.perform(post("/api/profils")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"athleteId":"ath-2","nom":"Amine","poidsKg":72,"tailleCm":178,"fatigue":3}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("APTE"));
    }
}
