package tobyspring.splearn.application.member;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import tobyspring.splearn.application.member.provided.MemberFinder;
import tobyspring.splearn.application.member.provided.MemberRegister;
import tobyspring.splearn.application.member.required.EmailSender;
import tobyspring.splearn.application.member.required.MemberRepository;
import tobyspring.splearn.domain.member.DuplicateEmailException;
import tobyspring.splearn.domain.member.DuplicateProfileException;
import tobyspring.splearn.domain.member.MemberInfoUpdateRequest;
import tobyspring.splearn.domain.member.Profile;
import tobyspring.splearn.domain.shared.Email;
import tobyspring.splearn.domain.member.Member;
import tobyspring.splearn.domain.member.MemberRegisterRequest;
import tobyspring.splearn.domain.member.PasswordEncoder;

@Service
@RequiredArgsConstructor
public class MemberModifyService implements MemberRegister {

    private final MemberRepository memberRepository;
    private final MemberFinder memberFinder;
    private final EmailSender emailSender;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public Member register(MemberRegisterRequest memberRegisterRequest) {

        validate(memberRegisterRequest);

        Member savedMember = memberRepository.save(
            Member.register(memberRegisterRequest, passwordEncoder)
        );

        sendWelcomeEmail(savedMember);

        return savedMember;
    }

    @Override
    @Transactional
    public Member activate(Long memberId) {
        Member findMember = memberFinder.find(memberId);

        findMember.activate();

        return memberRepository.save(findMember); // https://www.inflearn.com/community/questions/1643563
    }

    @Override
    @Transactional
    public Member deactivate(Long memberId) {
        Member findMember = memberFinder.find(memberId);

        findMember.deactivate();

        return memberRepository.save(findMember); // https://www.inflearn.com/community/questions/1643563
    }

    @Override
    @Transactional
    public Member updateInfo(Long memberId, MemberInfoUpdateRequest memberInfoUpdateRequest) {
        Member findMember = memberFinder.find(memberId);

        validateDuplicateProfile(findMember, memberInfoUpdateRequest.profileAddress());

        findMember.updateInfo(memberInfoUpdateRequest);

        return findMember;
    }

    private void validateDuplicateProfile(Member member, String profileAddress) {
        if (profileAddress.isEmpty()) {
            return;
        }
        Profile profile = member.getDetail().getProfile();
        if (profile != null && profile.matches(profileAddress)) {
            return;
        }
        if (memberRepository.findByProfile(new Profile(profileAddress)).isPresent()) {
            throw new DuplicateProfileException("이미 존재하는 프로필 주소 입니다: " + profileAddress);
        }
    }

    private void sendWelcomeEmail(Member savedMember) {
        emailSender.send(savedMember.getEmail(), "등록을 완료해주세요", "아래 링크를 클릭");
    }

    private void validate(MemberRegisterRequest memberRegisterRequest) {
        if (memberRepository.existsByEmail(new Email(memberRegisterRequest.email()))) {
            throw new DuplicateEmailException("중복된 이메일이 존재합니다.");
        }
    }
}
