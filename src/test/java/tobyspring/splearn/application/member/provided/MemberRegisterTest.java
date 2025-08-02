package tobyspring.splearn.application.member.provided;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import fixture.MemberInfoUpdateRequestFixture;
import fixture.MemberRegisterRequestFixture;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import tobyspring.splearn.SplearnTestConfiguration;
import tobyspring.splearn.domain.member.DuplicateEmailException;
import tobyspring.splearn.domain.member.DuplicateProfileException;
import tobyspring.splearn.domain.member.Member;
import tobyspring.splearn.domain.member.MemberInfoUpdateRequest;
import tobyspring.splearn.domain.member.MemberRegisterRequest;
import tobyspring.splearn.domain.member.MemberStatus;

@SpringBootTest
@Transactional
@Import(SplearnTestConfiguration.class)
class MemberRegisterTest {

    @Autowired
    private MemberRegister memberRegister;

    @Autowired
    private MemberFinder memberFinder;

    @Autowired
    private EntityManager entityManager;

    @Test
    void registerTest() {
        // given
        MemberRegisterRequest registerRequest = MemberRegisterRequestFixture.registerRequest();

        // when
        Member member = memberRegister.register(registerRequest);

        // then
        assertThat(member.getId()).isNotNull();
        assertThat(member.getStatus()).isEqualTo(MemberStatus.PENDING);
    }

    @Test
    void duplicateFailTest() {
        // given
        MemberRegisterRequest registerRequest = MemberRegisterRequestFixture.registerRequest();
        memberRegister.register(registerRequest);

        // when && then
        assertThatThrownBy(() -> memberRegister.register(registerRequest))
            .isInstanceOf(DuplicateEmailException.class);
    }

    @Test
    void activateTest() {
        //given
        Member member = registerMember();

        //when
        Member activatedMember = memberRegister.activate(member.getId());
        entityManager.flush();

        //then
        assertThat(activatedMember.getStatus()).isEqualTo(MemberStatus.ACTIVE);
        assertThat(activatedMember.getDetail().getActivatedAt()).isNotNull();
    }

    @Test
    void deactivateTest() {
        //given
        Member member = registerMember();

        memberRegister.activate(member.getId());
        entityManager.flush();
        entityManager.clear();

        //when
        Member deactivatedMember = memberRegister.deactivate(member.getId());
        entityManager.flush();

        //then
        assertThat(deactivatedMember.getStatus()).isEqualTo(MemberStatus.DEACTIVATED);
        assertThat(deactivatedMember.getDetail().getDeactivatedAt()).isNotNull();
    }

    @Test
    void updateInfoTest() {
        //given
        Member member = registerMember();

        memberRegister.activate(member.getId());
        entityManager.flush();
        entityManager.clear();

        MemberInfoUpdateRequest request = MemberInfoUpdateRequestFixture.registerRequest();

        //when
        Member updatedMember = memberRegister.updateInfo(member.getId(), request);

        //then
        assertThat(updatedMember.getDetail().getProfile()).isNotNull();
        assertThat(updatedMember.getDetail().getIntroduction()).isEqualTo(request.introduction());
    }

    @Test
    void updateInfoFailTest() {
        //given
        Member member = registerMember();
        memberRegister.activate(member.getId());
        memberRegister.updateInfo(
            member.getId(),
            new MemberInfoUpdateRequest("nickname", "profile", "introduction")
        );
        Member otherEmailMember = memberRegister.register(
            new MemberRegisterRequest("test2@splearn.app", "test-nickname", "secret-password")
        );
        memberRegister.activate(otherEmailMember.getId());
        entityManager.flush();
        entityManager.clear();

        //when && then
        assertThatThrownBy(() -> memberRegister.updateInfo(
            otherEmailMember.getId(),
            new MemberInfoUpdateRequest("nickname2", "profile", "introduction2"))
        )
            .isInstanceOf(DuplicateProfileException.class);
    }

    private Member registerMember() {
        Member member = memberRegister.register(
            MemberRegisterRequestFixture.registerRequest()
        );
        entityManager.flush();
        entityManager.clear();
        return member;
    }
}