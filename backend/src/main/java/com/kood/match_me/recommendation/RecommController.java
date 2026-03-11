package com.kood.match_me.recommendation;

import com.kood.match_me.user.UserEntity;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
public class RecommController {

    private final RecommServices recommServices;

    @GetMapping
    public ResponseEntity<List<UUID>> getRecommendations(@AuthenticationPrincipal UserEntity user) {
        return ResponseEntity.ok(recommServices.getRecommendations(user));
    }

    @PostMapping("/accept")
    public ResponseEntity<Void> acceptRecommendation(@AuthenticationPrincipal UserEntity currentUser, @RequestBody AcceptRequest request) {
        recommServices.acceptRecommendation(currentUser, request.acceptedUserId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/dismiss")
    public ResponseEntity<Void> dismissRecommendation(@AuthenticationPrincipal UserEntity currentUser, @RequestBody DismissRequest request) {
        recommServices.dismissRecommendation(currentUser, request.dismissedUserId);
        return ResponseEntity.ok().build();
    }

    // now it can read from an object that frontend sends in recommendation.js api
    public static class AcceptRequest {
        public UUID acceptedUserId;
    }

    public static class DismissRequest {
        public UUID dismissedUserId;
    }
}