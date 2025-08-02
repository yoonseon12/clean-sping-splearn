package tobyspring.splearn.domain.member;

import static org.springframework.util.Assert.state;

import java.util.Objects;

import org.hibernate.annotations.NaturalId;
import org.hibernate.annotations.NaturalIdCache;

import jakarta.persistence.Entity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import tobyspring.splearn.domain.AbstractEntity;
import tobyspring.splearn.domain.shared.Email;

@Getter
@Entity
@NaturalIdCache
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Member extends AbstractEntity {

    @NaturalId
    private Email email;

    private String nickname;

    private String passwordHash;

    private MemberStatus status;

    private MemberDetail detail;

    public static Member register(
        MemberRegisterRequest registerRequest,
        PasswordEncoder passwordEncoder
    ) {
        Member member = new Member();

        member.email = new Email(registerRequest.email());
        member.nickname = Objects.requireNonNull(registerRequest.nickname());
        member.passwordHash = Objects.requireNonNull(passwordEncoder.encode(registerRequest.password()));
        member.status = MemberStatus.PENDING;

        member.detail = MemberDetail.create();

        return member;
    }

    public void activate() {
        state(
            this.status == MemberStatus.PENDING,
            "PENDING 상태가 아닙니다."
        );

        status = MemberStatus.ACTIVE;
        detail.activate();
    }

    public void deactivate() {
        state(
            this.status == MemberStatus.ACTIVE,
            "ACTIVE 상태가 아닙니다."
        );

        status = MemberStatus.DEACTIVATED;
        detail.deactivate();
    }

    public boolean verifyPassword(String password, PasswordEncoder passwordEncoder) {
        return passwordEncoder.matches(password, this.passwordHash);
    }

    public void changeNickname(String nickname) {
        this.nickname = Objects.requireNonNull(nickname);
    }

    public void updateInfo(MemberInfoUpdateRequest updateRequest) {
        state(
            this.status == MemberStatus.ACTIVE,
            "등록 완료 상태가 아니면 정보를 수정할 수 없습니다"
        );
        this.nickname = Objects.requireNonNull(updateRequest.nickName());

        this.detail.updateInfo(updateRequest);
    }

    public void changePassword(String password, PasswordEncoder passwordEncoder) {
        this.passwordHash = passwordEncoder.encode(
            Objects.requireNonNull(password)
        );
    }
}

