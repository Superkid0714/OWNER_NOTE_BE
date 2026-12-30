package com.ownernote.deal.repository;

import com.ownernote.business.domain.Business;
import com.ownernote.deal.domain.Deal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@DataJpaTest
class DealRepositoryTest {

    @Autowired
    private TestEntityManager entities;
    @Autowired
    private DealRepository deals;

    @Test
    @DisplayName("회원의 사업장 거래만 조회하고 다른 사업장의 거래는 목록 건수에서도 제외한다")
    void scopesDetailAndPageToMember() {
        Business own = entities.persist(Business.create(1L));
        Business other = entities.persist(Business.create(2L));
        Deal mine = entities.persist(Deal.create(own.getBusinessId(), null, "내 거래", null, null, "mine"));
        Deal theirs = entities.persist(Deal.create(other.getBusinessId(), null, "다른 거래", null, null, "theirs"));
        entities.flush();
        entities.clear();

        assertThat(deals.findByMemberIdAndDealId(1L, mine.getDealId())).isPresent();
        assertThat(deals.findByMemberIdAndDealId(1L, theirs.getDealId())).isEmpty();
        var page = deals.findAllByMemberId(1L, PageRequest.of(0, 1));
        assertThat(page.getTotalElements()).isOne();
        assertThat(page.getContent()).extracting(Deal::getDealId).containsExactly(mine.getDealId());
        assertThat(deals.findAllByMemberId(3L, PageRequest.of(0, 1))).isEmpty();
    }
}
