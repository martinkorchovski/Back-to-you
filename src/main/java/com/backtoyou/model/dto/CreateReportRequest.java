package com.backtoyou.model.dto;

import com.backtoyou.model.domain.ReportType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record CreateReportRequest(
        @NotNull(message = "Type is required (LOST or FOUND)")
        ReportType type,

        @NotBlank(message = "Title is required")
        @Size(max = 150, message = "Title can have at most 150 characters")
        String title,

        @NotBlank(message = "Description is required")
        @Size(max = 2000, message = "Description can have at most 2000 characters")
        String description,

        @NotNull(message = "Category is required")
        Long categoryId,

        @NotBlank(message = "City is required")
        @Size(max = 100)
        String city,

        @NotBlank(message = "Location is required")
        @Size(max = 255)
        String location,

        @NotNull(message = "Date is required")
        @PastOrPresent(message = "Date cannot be in the future")
        LocalDate eventDate
) {
}