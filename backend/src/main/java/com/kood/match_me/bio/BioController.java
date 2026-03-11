package com.kood.match_me.bio;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/bio")
@RequiredArgsConstructor
public class BioController {

    private final BioService bioService;

    @PostMapping
    public ResponseEntity<BioDto> createBiographicalData(@RequestBody BioDto bioGraphDto) {
        return new ResponseEntity<>(bioService.createBiographicalData(bioGraphDto), HttpStatus.CREATED);
    }

    @GetMapping("/{biographId}")
    public ResponseEntity<BioDto> getBiographicalDataById(@PathVariable UUID biographId) {
        return bioService.getBiographicalDataById(biographId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{biographId}")
    public ResponseEntity<BioDto> updateBiographicalData(
            @PathVariable UUID biographId,
            @RequestBody BioDto bioGraphDto) {
        return ResponseEntity.ok(bioService.updateBiographicalData(biographId, bioGraphDto));
    }

    @DeleteMapping("/{biographId}")
    public ResponseEntity<Void> deleteBiographicalData(@PathVariable UUID biographId) {
        bioService.deleteBiographicalData(biographId);
        return ResponseEntity.noContent().build();
    }
}