package com.soonaemyoback.domain.stamp.vacation.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.soonaemyoback.domain.member.admin.dto.AdminLoginRequest;
import com.soonaemyoback.domain.stamp.vacation.dto.VacationCreateRequest;
import com.soonaemyoback.domain.stamp.vacation.entity.VacationSeason;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class VacationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${init.root-admin.login-id}")
    private String rootLoginId;

    @Value("${init.root-admin.password}")
    private String rootPassword;

    private MockHttpSession rootSession;

    @BeforeEach
    void setup() throws Exception {
        MvcResult rootResult = mockMvc.perform(post("/api/admin/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AdminLoginRequest(rootLoginId, rootPassword))))
                .andExpect(status().isOk())
                .andReturn();
        rootSession = (MockHttpSession) rootResult.getRequest().getSession();
    }

    @Test
    @DisplayName("인증 없이 방학 회차 생성 시 401 반환")
    void createVacation_noAuth_returns401() throws Exception {
        mockMvc.perform(post("/api/vacations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new VacationCreateRequest(2026, VacationSeason.WINTER, 8))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("같은 연도·시기의 방학 회차를 다시 생성하면 400 반환, 회차는 하나만 남는다")
    void createVacation_duplicate_returns400() throws Exception {
        mockMvc.perform(post("/api/vacations")
                        .session(rootSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new VacationCreateRequest(2026, VacationSeason.WINTER, 8))))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/vacations")
                        .session(rootSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new VacationCreateRequest(2026, VacationSeason.WINTER, 10))))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/vacations").session(rootSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].maxStamp").value(8));
    }
}
