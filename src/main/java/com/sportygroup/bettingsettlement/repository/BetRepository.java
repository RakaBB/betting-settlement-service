package com.sportygroup.bettingsettlement.repository;

import com.sportygroup.bettingsettlement.domain.Bet;
import com.sportygroup.bettingsettlement.domain.BetStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BetRepository extends JpaRepository<Bet, Long> {

    List<Bet> findByEventIdAndStatus(String eventId, BetStatus status);

    Optional<Bet> findByBetId(String betId);
}
