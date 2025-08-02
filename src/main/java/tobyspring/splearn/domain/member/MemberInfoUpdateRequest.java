package tobyspring.splearn.domain.member;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MemberInfoUpdateRequest(
    @Size(min = 2, max = 30) String nickName,
    @NotNull @Size(max = 15) String profileAddress,
    @NotNull String introduction
) {
}
