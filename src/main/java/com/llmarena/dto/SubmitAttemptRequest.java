package com.llmarena.dto;

import lombok.Data;
import java.util.UUID;

@Data
public class SubmitAttemptRequest {
    private UUID attemptId;
    private String submission;
}
