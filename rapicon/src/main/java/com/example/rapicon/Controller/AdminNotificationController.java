package com.example.rapicon.Controller;

import com.example.rapicon.DTO.BroadcastRequest;
import com.example.rapicon.Models.BroadcastLog;
import com.example.rapicon.Service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/notifications")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminNotificationController {

    private final NotificationService notificationService;

    @PostMapping("/broadcast")
    public ResponseEntity<Map<String, Object>> broadcast(
            @Valid @RequestBody BroadcastRequest req,
            Authentication auth) {

        String messageId = notificationService.broadcast(req, auth.getName());
        return ResponseEntity.accepted().body(Map.of(
                "status", "SENT",
                "messageId", messageId
        ));
    }

    @GetMapping("/history")
    public Page<BroadcastLog> history(Pageable pageable) {
        return notificationService.getBroadcastHistory(pageable);
    }
}
