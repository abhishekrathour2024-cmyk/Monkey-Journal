package com.ApniCompany.MonkeyJournal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class JournalEntryRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 100,
            message = "Title cannot exceed 100 characters")
    private String title;

    @NotBlank(message = "Content is required")
    @Size(max = 10000,
            message = "Content cannot exceed 10000 characters")
    private String content;
}