package tobyspring.splearn.domain.member;

public enum MemberStatus {

    PENDING("PENDING", "가입대기", ""),
    ACTIVE("ACTIVE", "가입", ""),
    DEACTIVATED("DEACTIVATED", "탈퇴", ""),
    ;

    private final String code;
    private final String title;
    private final String remark;

    MemberStatus(String code, String title, String remark) {
        this.code = code;
        this.title = title;
        this.remark = remark;
    }
}
