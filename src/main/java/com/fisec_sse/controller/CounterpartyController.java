package com.fisec_sse.controller;

import com.fisec_sse.dto.CounterpartyPositionDTO;
import com.fisec_sse.service.CounterpartyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class CounterpartyController {

    @Autowired
    private CounterpartyService counterpartyService;

    @GetMapping("/counterparty-positions")
    public ResponseEntity<Map<String, CounterpartyPositionDTO>> getCounterpartyPositions() {
        Map<String, CounterpartyPositionDTO> positions = counterpartyService.getCounterpartyPositions();

        if (positions == null || positions.isEmpty()) {
            // 204 No Content (or 404 if preferred)
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }

        return new ResponseEntity<>(positions, HttpStatus.OK);
    }



        @PostMapping("/counterparty/activate")
        public ResponseEntity<Map<String, Object>> activateCounterparty(@RequestParam String counterpartyName) {
            try {
                Map<String, Object> result = counterpartyService.activateCounterparty(counterpartyName);
                return ResponseEntity.ok(result);
            } catch (IllegalArgumentException ex) {
                Map<String, Object> error = Map.of(
                        "success", false,
                        "message", ex.getMessage()
                );
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }
        }

    @PostMapping("/counterparty/deactivate")
    public ResponseEntity<Map<String, Object>> deactivateCounterparty(@RequestParam String counterpartyName) {
        try {
            Map<String, Object> result = counterpartyService.deactivateCounterparty(counterpartyName);
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException ex) {
            Map<String, Object> error = Map.of(
                    "success", false,
                    "message", ex.getMessage()
            );
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }


}
