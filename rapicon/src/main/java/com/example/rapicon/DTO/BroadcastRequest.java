package com.example.rapicon.DTO;

import com.example.rapicon.Enum.NotificationType;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
@RequiredArgsConstructor
public class BroadcastRequest {
    @NotBlank @Size(max = 65)
    private String title;

    @NotBlank
    @Size(max = 240)
    private String body;

    private NotificationType type= NotificationType.LIKE;         // OFFER, ANNOUNCEMENT, etc.
    private String referenceId;             // e.g. offerId, for deep-linking
    private String imageUrl;                // optional
    private String audience = "all";        // maps to a topic: all, offers, gold_members...
}
