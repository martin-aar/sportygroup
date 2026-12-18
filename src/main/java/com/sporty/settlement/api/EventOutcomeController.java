package com.sporty.settlement.api;

import com.sporty.settlement.application.PublishEventOutcome;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public final class EventOutcomeController {

    private final PublishEventOutcome publishEventOutcome;

    public EventOutcomeController(PublishEventOutcome publishEventOutcome) {
        this.publishEventOutcome = publishEventOutcome;
    }

    @PostMapping("/event-outcomes")
    public ResponseEntity<Void> publish(@Valid @RequestBody EventOutcomeRequest request) {
        publishEventOutcome.execute(request.toOutcome());
        return ResponseEntity.accepted().build();
    }
}
