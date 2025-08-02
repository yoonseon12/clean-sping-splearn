package tobyspring.splearn.domain.member;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fixture.MemberFixture;
import fixture.MemberInfoUpdateRequestFixture;
import fixture.MemberRegisterRequestFixture;

class MemberTest {

    @Test
    @DisplayName("회원이 생성되면 상태는 PENDING 으로 설정된다.")
    void registerMember() {
        //given

        //when
        var member = MemberFixture.createMember();

        //then
        assertThat(member.getStatus()).isEqualTo(MemberStatus.PENDING);
        assertThat(member.getDetail().getRegistrationAt()).isNotNull();
    }

    @Test
    @DisplayName("이메일에 null이 주어졌을 때 예외가 발생한다.")
    void constructEmailNullTest() {
        //given
        MemberRegisterRequest nullEmailRequest = new MemberRegisterRequest(null, "Test", "secret");
        MockPasswordEncoder mockPasswordEncoder = new MockPasswordEncoder();

        //when && then
        assertThatThrownBy(() -> Member.register(nullEmailRequest, mockPasswordEncoder))
            .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("activate 메서드가 회원의 상태를 ACTIVE 로 변경한다.")
    void activateTest() {
        //given
        var member = MemberFixture.createMember();

        //when
        member.activate();

        //then
        assertThat(member.getStatus()).isEqualTo(MemberStatus.ACTIVE);
        assertThat(member.getDetail().getActivatedAt()).isNotNull();
    }

    @Test
    @DisplayName("회원상태가 PENDING 가 아닐 때 activate 메서드를 실행하면 예외가 발생한다.")
    void activateFailTest() {
        //given
        var member = MemberFixture.createMember();

        //when
        member.activate();

        //then
        assertThatThrownBy(() -> member.activate())
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("PENDING 상태가 아닙니다.");
    }

    @Test
    @DisplayName("deactivate 메서드가 회원의 상태를 DEACTIVATED 로 변경한다.")
    void deactivateTest() {
        //given
        var member = MemberFixture.createMember();

        member.activate();

        //when
        member.deactivate();

        //then
        assertThat(member.getStatus()).isEqualTo(MemberStatus.DEACTIVATED);
        assertThat(member.getDetail().getDeactivatedAt()).isNotNull();
    }

    @Test
    @DisplayName("회원상태가 ACTIVE 가 아닐 때 activate 메서드를 실행하면 예외가 발생한다.")
    void deactivateFailTest() {
        //given
        var member = MemberFixture.createMember();

        //when && then
        assertThatThrownBy(() -> member.deactivate())
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("ACTIVE 상태가 아닙니다.");
    }

    @Test
    @DisplayName("verifyPassword 메서드가 비밀번호를 검증한다.")
    void verifyPasswordTest() {
        //given
        MockPasswordEncoder mockPasswordEncoder = new MockPasswordEncoder();
        var member = Member.register(
            MemberRegisterRequestFixture.registerRequest(),
            mockPasswordEncoder
        );

        //when
        boolean result = member.verifyPassword("secret-password", mockPasswordEncoder);

        //then
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("changeNickname 메서드가 닉네임을 변경한다.")
    void changeNicknameTest() {
        //given
        var member = MemberFixture.createMember();

        //when
        member.changeNickname("Test123");

        //then
        assertThat(member.getNickname()).isEqualTo("Test123");
    }

    @Test
    @DisplayName("changePassword 메서드가 닉네임을 변경한다.")
    void changePasswordTest() {
        //given
        MockPasswordEncoder mockPasswordEncoder = new MockPasswordEncoder();
        var member = Member.register(
            MemberRegisterRequestFixture.registerRequest(),
            mockPasswordEncoder
        );

        //when
        member.changePassword("newPassword", mockPasswordEncoder);

        //then
        assertThat(member.verifyPassword("newPassword", mockPasswordEncoder)).isTrue();
    }

    @Test
    @DisplayName("updateInfo 메서드가 회원 정보를 변경한다.")
    void updateInfoTest() {
        //given
        var member = MemberFixture.createMember();
        member.activate();

        var request = MemberInfoUpdateRequestFixture.registerRequest();

        //when
        member.updateInfo(request);

        //then
        assertThat(member.getNickname()).isEqualTo("nickname");
        assertThat(member.getDetail().getProfile().address()).isEqualTo("profile");
        assertThat(member.getDetail().getIntroduction()).isEqualTo("introduction");
    }

    @Test
    @DisplayName("updateInfo 메서드가 회원 정보를 변경한다.")
    void updateInfoFailTest() {
        //given
        var member = MemberFixture.createMember();

        var request = MemberInfoUpdateRequestFixture.registerRequest();

        //when && then
        assertThatThrownBy(() -> member.updateInfo(request))
            .isInstanceOf(IllegalStateException.class);
    }
}