package com.ownernote.auth.service;

import com.ownernote.auth.controller.dto.SessionTokens;
import com.ownernote.auth.controller.dto.SocialLoginResult;
import com.ownernote.auth.service.KakaoClient.KakaoUser;
import com.ownernote.member.domain.Member;
import com.ownernote.member.domain.OAuthProvider;
import com.ownernote.member.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Optional;

import static com.ownernote.member.controller.dto.Member.from;

@Service
@Profile("!local")
@RequiredArgsConstructor
public class KakaoLoginService {

    private final KakaoClient kakaoClient;
    private final MemberRepository members;
    private final SessionTokenService tokens;
    private final TransactionTemplate transaction;

    public SocialLoginResult login(String accessToken) {
        KakaoUser kakaoUser = kakaoClient.verify(accessToken);
        try {
            return transaction.execute(status -> findMember(kakaoUser)
                    .map(member -> login(member, false))
                    .orElseGet(() -> register(kakaoUser)));
        } catch (DuplicateSocialMember exception) {
            // 동시에 가입한 요청이 먼저 저장한 회원을 새 트랜잭션에서 조회한다.
            return transaction.execute(status -> findMember(kakaoUser)
                    .map(member -> login(member, false))
                    .orElseThrow(() -> exception.failure));
        }
    }

    private Optional<Member> findMember(KakaoUser user) {
        return members.findByOauthProviderAndSocialUserId(OAuthProvider.KAKAO, user.socialUserId());
    }

    private SocialLoginResult register(KakaoUser user) {
        Member member = Member.create(OAuthProvider.KAKAO, user.socialUserId(), user.email(), user.name());
        try {
            members.saveAndFlush(member);
        } catch (DataIntegrityViolationException exception) {
            throw new DuplicateSocialMember(exception);
        }
        return login(member, true);
    }

    private SocialLoginResult login(Member member, boolean isNewMember) {
        MDC.put("memberId", member.getMemberId().toString());
        SessionTokens session = tokens.issue(member.getMemberId());
        return SocialLoginResult.of(from(member), isNewMember, session);
    }

    private static final class DuplicateSocialMember extends RuntimeException {

        private final DataIntegrityViolationException failure;

        private DuplicateSocialMember(DataIntegrityViolationException failure) {
            super(failure);
            this.failure = failure;
        }
    }
}
