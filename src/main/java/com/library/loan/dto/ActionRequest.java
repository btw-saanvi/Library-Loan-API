package com.library.loan.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ActionRequest {
    @NotNull(message = "Book ID is mandatory")
    private Long bookId;

    @NotBlank(message = "Borrower name is mandatory")
    private String borrowerName;
}
