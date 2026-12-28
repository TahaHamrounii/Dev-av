package com.sport.entrainement.fitness;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sport.entrainement.fitness.interfaces.rest.dto.CreateProfilRequest;
import com.sport.entrainement.fitness.interfaces.rest.dto.EnregistrerBilanRequest;
import com.sport.entrainement.fitness.interfaces.rest.dto.EnregistrerRecuperationRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class FitnessApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void devraitCreerProfilEnregistrerBilanEtConsulterAptitude() throws Exception {
        CreateProfilRequest createReq = new CreateProfilRequest(
                "ath-202",
                "Amira Ben Ali",
                62.0,
                168.0,
                56,
                8,
                3
        );

        mockMvc.perform(post("/api/fitness/profils")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statutAptitude").value("APTE"))
                .andExpect(jsonPath("$.categorieImc").value("NORMAL"));

        EnregistrerBilanRequest bilanReq = new EnregistrerBilanRequest(62.5, 74, 4, 9);
        mockMvc.perform(post("/api/fitness/profils/ath-202/bilans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bilanReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statutAptitude").value("SURENTRAINEMENT"));

        mockMvc.perform(get("/api/fitness/profils/ath-202/aptitude"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statutAptitude").value("SURENTRAINEMENT"));

        EnregistrerRecuperationRequest recupReq = new EnregistrerRecuperationRequest(3);
        mockMvc.perform(post("/api/fitness/profils/ath-202/recuperation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(recupReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statutAptitude").value("APTE"));
    }
}
