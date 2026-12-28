package com.sport.entrainement.training;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sport.entrainement.training.domain.model.ObjectifEntrainement;
import com.sport.entrainement.training.domain.model.TypeSeance;
import com.sport.entrainement.training.interfaces.rest.dto.CreateProgrammeRequest;
import com.sport.entrainement.training.interfaces.rest.dto.CreateSeanceRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TrainingApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void devraitCreerProgrammePlanifierEtTerminerSeance() throws Exception {
        CreateProgrammeRequest progReq = new CreateProgrammeRequest(
                "ath-101",
                "Preparation 10km",
                ObjectifEntrainement.ENDURANCE,
                LocalDate.now(),
                LocalDate.now().plusWeeks(6)
        );

        String progJson = mockMvc.perform(post("/api/training/programmes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(progReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("ACTIF"))
                .andReturn().getResponse().getContentAsString();

        String programmeId = objectMapper.readTree(progJson).get("id").asText();

        CreateSeanceRequest seanceReq = new CreateSeanceRequest(
                "ath-101",
                java.util.UUID.fromString(programmeId),
                "Footing Endurance",
                TypeSeance.CARDIO,
                LocalDateTime.now().plusHours(2),
                60,
                7,
                List.of()
        );

        String seanceJson = mockMvc.perform(post("/api/training/seances")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(seanceReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("PLANIFIEE"))
                .andReturn().getResponse().getContentAsString();

        String seanceId = objectMapper.readTree(seanceJson).get("id").asText();

        mockMvc.perform(post("/api/training/seances/" + seanceId + "/demarrer"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("EN_COURS"));

        mockMvc.perform(post("/api/training/seances/" + seanceId + "/terminer"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("TERMINEE"))
                .andExpect(jsonPath("$.chargeCalculee.score").value(462.0));

        mockMvc.perform(get("/api/training/seances?athleteId=ath-101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(seanceId));
    }
}
