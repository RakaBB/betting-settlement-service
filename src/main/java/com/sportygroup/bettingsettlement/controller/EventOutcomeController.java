package com.sportygroup.bettingsettlement.controller;

import com.sportygroup.bettingsettlement.dto.EventOutcomeRequest;
import com.sportygroup.bettingsettlement.service.EventOutcomeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/event-outcomes")
@Tag(name = "Event Outcomes", description = "Publish sports event results to trigger bet settlement")
public class EventOutcomeController {

    private static final Logger log = LoggerFactory.getLogger(EventOutcomeController.class);

    private final EventOutcomeService eventOutcomeService;

    public EventOutcomeController(EventOutcomeService eventOutcomeService) {
        this.eventOutcomeService = eventOutcomeService;
    }

    @PostMapping
    @Operation(summary = "Publish event outcome",
               description = "Publishes the result of a sports event to Kafka. " +
                             "The system will then settle all matching PENDING bets asynchronously.")
    public ResponseEntity<Void> publishOutcome(@Valid @RequestBody EventOutcomeRequest request) {
        log.info("POST /api/event-outcomes — eventId={}", request.eventId());
        eventOutcomeService.publishEventOutcome(request);
        return ResponseEntity.accepted().build();
    }
}
