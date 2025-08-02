package fixture;

import tobyspring.splearn.domain.member.MemberInfoUpdateRequest;

public class MemberInfoUpdateRequestFixture {

    public static MemberInfoUpdateRequest registerRequest() {
        return new MemberInfoUpdateRequest("nickname", "profile", "introduction");
    }
}