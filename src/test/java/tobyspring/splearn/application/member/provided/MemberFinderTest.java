package tobyspring.splearn.application.member.provided;

import static org.assertj.core.api.Assertions.assertThat;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import fixture.MemberRegisterRequestFixture;
import jakarta.persistence.EntityManager;
import tobyspring.splearn.SplearnTestConfiguration;
import tobyspring.splearn.application.member.required.MemberRepository;
import tobyspring.splearn.domain.member.Member;

@SpringBootTest
@Transactional
@Import(SplearnTestConfiguration.class)
class MemberFinderTest {

    @Autowired
    private MemberFinder memberFinder;

    @Autowired
    private MemberRegister memberRegister;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void findTest() {
        //given
        Member member = memberRegister.register(MemberRegisterRequestFixture.registerRequest());
        entityManager.flush();
        entityManager.clear();

        //when
        Member findMember = memberFinder.find(member.getId());

        //then
        assertThat(findMember.getId()).isEqualTo(member.getId());
    }

    @Test
    void findFailTest() {
        //given
        Long notExistsMemberId = 999L;

        //when && then
        Assertions.assertThatThrownBy(() -> memberFinder.find(notExistsMemberId))
            .isInstanceOf(IllegalArgumentException.class);
    }

}