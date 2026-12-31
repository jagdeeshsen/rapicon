package com.example.rapicon.Models;

import com.example.rapicon.DTO.BroadcastRequest;
import com.example.rapicon.Enum.NotificationType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "broadcast_log")
@Getter @Setter
@NoArgsConstructor
public class BroadcastLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, length = 500)
    private String body;

    @Column(length = 30)
    private NotificationType type;            // OFFER, ANNOUNCEMENT...

    @Column(length = 50)
    private String audience;        // topic name

    private String referenceId;     // offerId etc.

    @Column(nullable = false, length = 100)
    private String sentBy;          // admin username

    private String fcmMessageId;    // id returned by FCM

    @Column(nullable = false, length = 20)
    private String status;          // SENT / FAILED

    @Column(length = 500)
    private String errorMessage;

    @Column(nullable = false, updatable = false)
    private LocalDateTime sentAt;

    @PrePersist
    void onCreate() {
        sentAt = LocalDateTime.now();
    }

    public static BroadcastLog of(BroadcastRequest req, String adminUser,
                                  String messageId, String status, String error) {
        BroadcastLog log = new BroadcastLog();
        log.setTitle(req.getTitle());
        log.setBody(req.getBody());
        log.setType(req.getType());
        log.setAudience(req.getAudience());
        log.setReferenceId(req.getReferenceId());
        log.setSentBy(adminUser);
        log.setFcmMessageId(messageId);
        log.setStatus(status);
        log.setErrorMessage(error);
        return log;
    }
}
