package fixture;

import org.springframework.test.util.ReflectionTestUtils;

import tobyspring.splearn.domain.member.Member;
import tobyspring.splearn.domain.member.MockPasswordEncoder;

public class MemberFixture {

    public static Member createMember() {
        return Member.register(
            MemberRegisterRequestFixture.registerRequest(),
            new MockPasswordEncoder()
        );
    }

    public static Member createMember(Long id) {
        Member member = Member.register(
            MemberRegisterRequestFixture.registerRequest(),
            new MockPasswordEncoder()
        );
        ReflectionTestUtils.setField(member, "id", id);
        return member;
    }
}
