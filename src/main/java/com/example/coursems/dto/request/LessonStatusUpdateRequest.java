package com.example.coursems.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LessonStatusUpdateRequest {
    @NotNull(message = "Trạng thái hiển thị (isPublished) không được để trống")
    private Boolean isPublished;
}
