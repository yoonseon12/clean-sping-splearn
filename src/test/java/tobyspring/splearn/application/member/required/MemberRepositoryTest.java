package tobyspring.splearn.application.member.required;

import static org.assertj.core.api.Assertions.assertThat;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import fixture.MemberFixture;
import jakarta.persistence.EntityManager;

@DataJpaTest
class MemberRepositoryTest {

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void createMember() {
        //given
        var member = MemberFixture.createMember();

        //when
        var savedMember = memberRepository.save(member);
        entityManager.flush();

        //then
        assertThat(savedMember.getId()).isNotNull();
    }

    @Test
    void memberDetailPersistTest() {
        //given
        var member = MemberFixture.createMember();
        var savedMember = memberRepository.save(member);

        entityManager.flush();
        entityManager.clear();

        //when
        var findMember = memberRepository.findById(savedMember.getId())
            .orElseThrow();

        //then
        assertThat(findMember.getDetail().getRegistrationAt()).isNotNull();
    }

    @Test
    void duplicateEmailFail() {
        //given
        var member = MemberFixture.createMember();
        memberRepository.save(member);

        var member2 = MemberFixture.createMember();

        //when && then
        Assertions.assertThatThrownBy(() -> memberRepository.save(member2))
            .isInstanceOf(DataIntegrityViolationException.class);
    }
}