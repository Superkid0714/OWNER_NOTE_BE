package com.ownernote.deal.repository;

import com.ownernote.deal.domain.Deal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface DealRepository extends Repository<Deal, Long> {

    @Query("""
            select d from Deal d join Business b on b.businessId = d.businessId
            where b.memberId = :memberId and d.dealId = :dealId
            """)
    Optional<Deal> findByMemberIdAndDealId(@Param("memberId") Long memberId, @Param("dealId") Long dealId);

    @Query("""
            select d from Deal d join Business b on b.businessId = d.businessId
            where b.memberId = :memberId
            """)
    Page<Deal> findAllByMemberId(@Param("memberId") Long memberId, Pageable pageable);
}
