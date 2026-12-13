package com.soonaemyoback.domain.stamp.vacationStamp.controller;

import static org.assertj.core.api.Assertions.assertThat;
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
import com.soonaemyoback.domain.member.member.repository.MemberRepository;
import com.soonaemyoback.domain.stamp.giveStamp.entity.GiveStamp;
import com.soonaemyoback.domain.stamp.giveStamp.repository.GiveStampRepository;
import com.soonaemyoback.domain.stamp.stamp.entity.StampKind;
import com.soonaemyoback.domain.stamp.vacation.dto.VacationCreateRequest;
import com.soonaemyoback.domain.stamp.vacation.entity.VacationSeason;
import com.soonaemyoback.domain.stamp.vacationStamp.dto.VacationStampAddRequest;
import com.soonaemyoback.domain.stamp.vacationStamp.repository.VacationStampRepository;

import jakarta.persistence.EntityManager;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class VacationStampControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private VacationStampRepository vacationStampRepository;

    @Autowired
    private GiveStampRepository giveStampRepository;

    @Autowired
    private EntityManager entityManager;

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

    // ── 방학 스탬프 부여·박탈 ─────────────────────────────────────────────────

    /** 홍길동을 겨울 회차에 추가하고 그 방학 스탬프판 id를 반환 */
    private Long addHongToWinter() throws Exception {
        addParticipants(winterId, List.of(hongId)).andExpect(status().isOk());
        MvcResult result = mockMvc.perform(
                        get("/api/vacations/" + winterId + "/stamps").session(rootSession))
                .andReturn();
        return objectMapper
                .readTree(result.getResponse().getContentAsString())
                .get(0)
                .get("vacationStampId")
                .asLong();
    }

    private ResultActions give(Long vacationStampId) throws Exception {
        return mockMvc.perform(
                post("/api/vacation-stamps/" + vacationStampId + "/give").session(rootSession));
    }

    private ResultActions revoke(Long vacationStampId) throws Exception {
        return mockMvc.perform(
                post("/api/vacation-stamps/" + vacationStampId + "/revoke").session(rootSession));
    }

    /** 영속성 컨텍스트를 비워 이후 조회가 DB에 저장된 값을 읽게 한다 */
    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    @DisplayName("인증 없이 방학 스탬프 부여 시 401 반환")
    void giveVacationStamp_noAuth_returns401() throws Exception {
        Long vacationStampId = addHongToWinter();

        mockMvc.perform(post("/api/vacation-stamps/" + vacationStampId + "/give"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("방학 스탬프 부여 시 방학 스탬프 수 +1, 누적 스탬프 수 +1, 이력은 방학 스탬프판을 가리킨다")
    void giveVacationStamp_updatesCountsAndHistory() throws Exception {
        Long vacationStampId = addHongToWinter();

        give(vacationStampId)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stampNum").value(1));
        flushAndClear();

        assertThat(vacationStampRepository
                        .findById(vacationStampId)
                        .orElseThrow()
                        .getStampNum())
                .isEqualTo(1);
        assertThat(memberRepository.findById(hongId).orElseThrow().getTotalStampCount())
                .isEqualTo(1);

        List<GiveStamp> histories = giveStampRepository.findAll();
        assertThat(histories).hasSize(1);
        GiveStamp history = histories.get(0);
        assertThat(history.getVacationStamp().getId()).isEqualTo(vacationStampId);
        assertThat(history.getStamp()).isNull();
        assertThat(history.getMember().getId()).isEqualTo(hongId);
        assertThat(history.getStampKind()).isEqualTo(StampKind.FOOD);
        assertThat(history.getDelta()).isEqualTo(1);
    }

    @Test
    @DisplayName("방학 스탬프 부여 후 박탈하면 두 수가 원래대로 돌아오고 이력은 +1, -1 두 행이 남는다")
    void revokeVacationStamp_restoresCountsAndKeepsHistory() throws Exception {
        Long vacationStampId = addHongToWinter();

        give(vacationStampId).andExpect(status().isOk());
        revoke(vacationStampId)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stampNum").value(0));
        flushAndClear();

        assertThat(vacationStampRepository
                        .findById(vacationStampId)
                        .orElseThrow()
                        .getStampNum())
                .isEqualTo(0);
        assertThat(memberRepository.findById(hongId).orElseThrow().getTotalStampCount())
                .isEqualTo(0);

        List<GiveStamp> histories = giveStampRepository.findAll();
        assertThat(histories).extracting(GiveStamp::getDelta).containsExactlyInAnyOrder(1, -1);
        assertThat(histories)
                .allSatisfy(history ->
                        assertThat(history.getVacationStamp().getId()).isEqualTo(vacationStampId));
    }

    @Test
    @DisplayName("방학 스탬프가 0개일 때 박탈하면 400 반환, 아무 값도 바뀌지 않는다")
    void revokeVacationStamp_alreadyZero_changesNothing() throws Exception {
        Long vacationStampId = addHongToWinter();

        revoke(vacationStampId).andExpect(status().isBadRequest());
        flushAndClear();

        assertThat(vacationStampRepository
                        .findById(vacationStampId)
                        .orElseThrow()
                        .getStampNum())
                .isEqualTo(0);
        assertThat(memberRepository.findById(hongId).orElseThrow().getTotalStampCount())
                .isEqualTo(0);
        assertThat(giveStampRepository.findAll()).isEmpty();
    }

    // ── 봉사자 본인 조회 (공개) ────────────────────────────────────────────────

    private ResultActions lookup(String name, String studentNum) throws Exception {
        // 세션 없이 호출한다 (로그인 불필요)
        return mockMvc.perform(
                get("/api/member/vacation-stamps").param("name", name).param("studentNum", studentNum));
    }

    @Test
    @DisplayName("이름과 학번이 일치하면 로그인 없이 본인의 방학 스탬프판만 조회된다")
    void getMemberVacationStamps_returnsOnlyOwnBoards() throws Exception {
        Long hongStampId = addHongToWinter();
        addParticipants(winterId, List.of(kimId)).andExpect(status().isOk());
        addParticipants(summerId, List.of(kimId)).andExpect(status().isOk());
        give(hongStampId).andExpect(status().isOk());

        lookup("홍길동", "2024001")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].year").value(2026))
                .andExpect(jsonPath("$[0].season").value("WINTER"))
                .andExpect(jsonPath("$[0].maxStamp").value(8))
                .andExpect(jsonPath("$[0].stampNum").value(1));
    }

    @Test
    @DisplayName("이름과 학번 중 하나라도 다르면 빈 목록을 반환한다")
    void getMemberVacationStamps_mismatch_returnsEmpty() throws Exception {
        addHongToWinter();

        // 학번은 맞지만 다른 사람의 이름
        lookup("김철수", "2024001")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        // 이름은 맞지만 다른 사람의 학번
        lookup("홍길동", "2024002")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        // 이름의 일부만 입력
        lookup("길동", "2024001")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
