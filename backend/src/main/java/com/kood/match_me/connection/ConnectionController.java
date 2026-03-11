package com.kood.match_me.connection;

import com.kood.match_me.recommendation.RecommController;
import com.kood.match_me.user.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/connections")
@RequiredArgsConstructor
public class ConnectionController {

    private final ConnectionService connectServices;
    private final ConnectionService connectionService;

    @GetMapping
    public ResponseEntity<List<ConnectionDto>> getUserConnections(@AuthenticationPrincipal UserEntity user) {
        return ResponseEntity.ok(connectionService.getConnectionsByUserId(user.getId()));
    }

    @GetMapping("/accepted")
    public ResponseEntity<List<ConnectionDto>> getUserAcceptedConnections(@AuthenticationPrincipal UserEntity user) {
        return ResponseEntity.ok(connectionService.getAcceptedConnectionsByUserId(user.getId()));
    }

    @GetMapping("{userId}")
    public ResponseEntity<List<ConnectionDto>> getConnectionsByUserId(@PathVariable UUID userId) {
        return ResponseEntity.ok(connectionService.getConnectionsByUserId(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ConnectionDto> getConnection(@PathVariable UUID id) {
        ConnectionDto connectionDto = ConnectionDto.fromConnection(connectServices.findConnectionById(id));
        return ResponseEntity.ok(connectionDto);
    }

    @GetMapping("/pending")
    public ResponseEntity<List<UUID>> getPendingReceivedConnectionsForUser(@AuthenticationPrincipal UserEntity user) {
        return ResponseEntity.ok(connectionService.getPendingReceivedConnectionsForUser(user));
    }

    @PostMapping("/accept")
    public ResponseEntity<Void> acceptReceivedConnectionRequest(@AuthenticationPrincipal UserEntity user, @RequestBody RecommController.AcceptRequest acceptRequest) {
        connectionService.acceptReceivedConnectionRequest(user, acceptRequest.acceptedUserId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/disconnect/{connectId}")
    public ResponseEntity<?> disconnect(@PathVariable UUID connectId, @AuthenticationPrincipal UserEntity user) {
        connectionService.disconnectUser(connectId, user);
        return ResponseEntity.ok("Disconnected successfully");
    }
}