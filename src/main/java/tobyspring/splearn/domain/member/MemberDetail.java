package tobyspring.splearn.domain.member;

import java.time.LocalDateTime;
import java.util.Objects;

import org.hibernate.annotations.NaturalIdCache;
import org.springframework.util.Assert;

import jakarta.persistence.Entity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import tobyspring.splearn.domain.AbstractEntity;

@Getter
@Entity
@NaturalIdCache
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MemberDetail extends AbstractEntity {

    private Profile profile;

    private String introduction;

    private LocalDateTime registrationAt;

    private LocalDateTime activatedAt;

    private LocalDateTime deactivatedAt;

    static MemberDetail create() {
        MemberDetail memberDetail = new MemberDetail();
        memberDetail.registrationAt = LocalDateTime.now();
        return memberDetail;
    }

    void activate() {
        Assert.isTrue(
            activatedAt == null,
            "이미 activateAt 이 설정되어 있습니다."
        );
        this.activatedAt = LocalDateTime.now();
    }

    void deactivate() {
        Assert.isTrue(
            deactivatedAt == null,
            "이미 deactivateAt 이 설정되어 있습니다."
        );
        this.deactivatedAt = LocalDateTime.now();
    }

    void updateInfo(MemberInfoUpdateRequest updateRequest) {
        this.profile = new Profile(updateRequest.profileAddress());
        this.introduction = Objects.requireNonNull(updateRequest.introduction());
    }
}

