package com.example.gbpssync.web;

import com.example.gbpssync.api.GbpsPayload;
import com.example.gbpssync.service.GbpsIngestionService;
import com.example.gbpssync.service.ProcessingResult;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/gbps")
public class GbpsWebhookController {

    private final GbpsIngestionService ingestionService;

    public GbpsWebhookController(GbpsIngestionService ingestionService) {
        this.ingestionService = ingestionService;
    }

    @PostMapping("/sync")
    public ResponseEntity<ProcessingResult> ingest(@Valid @RequestBody GbpsPayload payload) {
        return ResponseEntity.ok(ingestionService.process(payload));
    }
}
