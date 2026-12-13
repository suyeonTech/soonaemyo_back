package com.soonaemyoback.domain.stamp.vacationStamp.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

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
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.soonaemyoback.domain.member.admin.dto.AdminLoginRequest;
import com.soonaemyoback.domain.member.member.dto.MemberBatchCreateRequest;
import com.soonaemyoback.domain.member.member.dto.MemberCreateRequest;
import com.soonaemyoback.domain.stamp.vacation.dto.VacationCreateRequest;
import com.soonaemyoback.domain.stamp.vacation.entity.VacationSeason;
import com.soonaemyoback.domain.stamp.vacationStamp.dto.VacationStampAddRequest;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class VacationStampControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${init.root-admin.login-id}")
    private String rootLoginId;

    @Value("${init.root-admin.password}")
    private String rootPassword;

    private MockHttpSession rootSession;

    /** 홍길동, 김철수의 부원 id */
    private Long hongId;

    private Long kimId;

    /** 2026 겨울, 2027 여름 회차 id */
    private Long winterId;

    private Long summerId;

    @BeforeEach
    void setup() throws Exception {
        MvcResult rootResult = mockMvc.perform(post("/api/admin/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AdminLoginRequest(rootLoginId, rootPassword))))
                .andExpect(status().isOk())
                .andReturn();
        rootSession = (MockHttpSession) rootResult.getRequest().getSession();

        MemberBatchCreateRequest batchRequest = new MemberBatchCreateRequest(
                List.of(
                        new MemberCreateRequest("홍길동", "2024001", 2024, 1),
                        new MemberCreateRequest("김철수", "2024002", 2024, 2)),
                2025,
                1);
        MvcResult membersResult = mockMvc.perform(post("/api/members")
                        .session(rootSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(batchRequest)))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode members = objectMapper.readTree(membersResult.getResponse().getContentAsString());
        hongId = members.get(0).get("id").asLong();
        kimId = members.get(1).get("id").asLong();

        winterId = createVacation(2026, VacationSeason.WINTER);
        summerId = createVacation(2027, VacationSeason.SUMMER);
    }

    private Long createVacation(int year, VacationSeason season) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/vacations")
                        .session(rootSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new VacationCreateRequest(year, season, 8))))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper
                .readTree(result.getResponse().getContentAsString())
                .get("id")
                .asLong();
    }

    private ResultActions addParticipants(Long vacationId, List<Long> memberIds) throws Exception {
        return mockMvc.perform(post("/api/vacations/" + vacationId + "/stamps")
                .session(rootSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new VacationStampAddRequest(memberIds))));
    }

    @Test
    @DisplayName("이미 추가된 부원을 다시 추가하면 건너뛰고, 스탬프판은 한 장만 남는다")
    void addParticipants_alreadyAdded_skips() throws Exception {
        addParticipants(winterId, List.of(hongId))
                .andExpect(status().isOk())
                .andExpect(content().string("1"));

        // 홍길동은 이미 있으므로 김철수만 새로 추가된다
        addParticipants(winterId, List.of(hongId, kimId))
                .andExpect(status().isOk())
                .andExpect(content().string("1"));

        mockMvc.perform(get("/api/vacations/" + winterId + "/stamps").session(rootSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @DisplayName("등록되지 않은 부원이 섞여 있으면 400 반환, 아무도 추가되지 않는다")
    void addParticipants_unknownMember_addsNobody() throws Exception {
        addParticipants(winterId, List.of(hongId, 999_999L)).andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/vacations/" + winterId + "/stamps").session(rootSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("회차별 스탬프판 조회에는 다른 회차의 참여자가 섞이지 않는다")
    void getVacationStamps_onlyThatVacation() throws Exception {
        addParticipants(winterId, List.of(hongId)).andExpect(status().isOk());
        addParticipants(summerId, List.of(kimId)).andExpect(status().isOk());

        mockMvc.perform(get("/api/vacations/" + winterId + "/stamps").session(rootSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].memberId").value(hongId))
                .andExpect(jsonPath("$[0].stampNum").value(0));
    }
}
