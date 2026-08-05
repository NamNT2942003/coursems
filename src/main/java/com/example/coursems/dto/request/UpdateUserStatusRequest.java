package com.example.coursems.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateUserStatusRequest {
    @JsonFormat(shape = JsonFormat.Shape.BOOLEAN)
    @NotNull(message = "Trạng thái không được để trống")
    private Boolean isActive;
}
