package com.sport.training;

import com.sport.training.domain.Seance;
import com.sport.training.domain.SeanceFactory;
import com.sport.training.domain.StatutSeance;
import com.sport.training.domain.TypeSeance;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TrainingApplicationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void devraitBloquerSeanceIntenseEnSurentrainement() {
        assertThatThrownBy(() -> SeanceFactory.creer("ath-1", TypeSeance.CARDIO, 45, 8, "SURENTRAINEMENT"))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void devraitPlanifierEtTerminerSeance() throws Exception {
        Seance s = SeanceFactory.creer("ath-1", TypeSeance.CARDIO, 50, 8, "APTE");
        s.terminer();
        assertThat(s.getStatut()).isEqualTo(StatutSeance.TERMINEE);
        assertThat(s.getCharge()).isEqualTo(480.0);

        mockMvc.perform(post("/api/seances")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"athleteId":"ath-1","type":"CARDIO","dureeMinutes":40,"intensite":7}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("PLANIFIEE"));
    }
}
