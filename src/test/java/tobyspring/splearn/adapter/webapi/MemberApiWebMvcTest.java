package tobyspring.splearn.adapter.webapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.times;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import fixture.MemberFixture;
import fixture.MemberRegisterRequestFixture;
import tobyspring.splearn.application.member.provided.MemberRegister;
import tobyspring.splearn.domain.member.Member;
import tobyspring.splearn.domain.member.MemberRegisterRequest;

@WebMvcTest(MemberApi.class)
class MemberApiWebMvcTest {

    @MockitoBean
    private MemberRegister memberRegister;

    @Autowired
    private MockMvcTester mockMvcTester;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void register() throws JsonProcessingException {
        //given
        Member member = MemberFixture.createMember(1L);
        given(memberRegister.register(any(MemberRegisterRequest.class))).willReturn(member);

        MemberRegisterRequest memberRegisterRequest = MemberRegisterRequestFixture.registerRequest();

        String requestJson = objectMapper.writeValueAsString(memberRegisterRequest);

        //when
        var content = mockMvcTester.post().uri("/api/members")
            .contentType(MediaType.APPLICATION_JSON)
            .content(requestJson);

        //then
        assertThat(content)
            .hasStatusOk()
            .bodyJson()
            .extractingPath("$.memberId").isEqualTo(1);

        then(memberRegister).should(times(1))
            .register(any(MemberRegisterRequest.class));
    }

    @Test
    void registerFailTest() throws JsonProcessingException {
        //given

        MemberRegisterRequest memberRegisterRequest = new MemberRegisterRequest("invalid_email", "test-nickname", "secret-password");

        String requestJson = objectMapper.writeValueAsString(memberRegisterRequest);

        //when
        var content = mockMvcTester.post().uri("/api/members")
            .contentType(MediaType.APPLICATION_JSON)
            .content(requestJson);

        //then
        assertThat(content)
            .hasStatus(HttpStatus.BAD_REQUEST);

        then(memberRegister).should(times(0))
            .register(any(MemberRegisterRequest.class));
    }
}