package com.sportygroup.bettingsettlement.controller;

import com.sportygroup.bettingsettlement.dto.BetResponse;
import com.sportygroup.bettingsettlement.repository.BetRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bets")
@Tag(name = "Bets", description = "Query bet status")
public class BetController {

    private static final Logger log = LoggerFactory.getLogger(BetController.class);

    private final BetRepository betRepository;

    public BetController(BetRepository betRepository) {
        this.betRepository = betRepository;
    }

    @GetMapping
    @Operation(summary = "List all bets", description = "Returns all bets with their current status.")
    public List<BetResponse> getAllBets() {
        log.info("GET /api/bets");
        return betRepository.findAll().stream().map(BetResponse::from).toList();
    }

    @GetMapping("/{betId}")
    @Operation(summary = "Get bet by ID")
    public ResponseEntity<BetResponse> getBetById(@PathVariable String betId) {
        log.info("GET /api/bets/{}", betId);
        return betRepository.findByBetId(betId)
            .map(BetResponse::from)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
}
