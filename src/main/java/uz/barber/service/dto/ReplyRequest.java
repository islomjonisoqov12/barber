package uz.barber.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReplyRequest(
        @NotBlank(message = "Javob matnini kiriting") @Size(max = 500, message = "Javob 500 belgidan oshmasin") String text) {
}
