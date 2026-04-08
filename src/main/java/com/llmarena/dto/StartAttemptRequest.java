package com.llmarena.dto;

import lombok.Data;
import java.util.UUID;

@Data
public class StartAttemptRequest {
    private UUID teamId;
    private UUID challengeId;
}
