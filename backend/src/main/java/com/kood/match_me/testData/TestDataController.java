package com.kood.match_me.testData;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/test_data")
public class TestDataController {

    private final TestDataPopulator testDataPopulator;
    private final DropDatabase dropDatabase;

    @PostMapping
    public ResponseEntity<Void> populate(@RequestBody int count) {
        testDataPopulator.populate(count);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteUserRelatedData() {
        dropDatabase.deleteUserRelatedData();
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/tables")
    public ResponseEntity<Void> deleteUserRelatedTables() {
        dropDatabase.deleteUserRelatedTables();
        return ResponseEntity.ok().build();
    }
}
