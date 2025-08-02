package fixture;

import tobyspring.splearn.domain.member.MemberRegisterRequest;

public class MemberRegisterRequestFixture {

    public static MemberRegisterRequest registerRequest() {
        return new MemberRegisterRequest("test@splearn.app", "test-nickname", "secret-password");
    }
}