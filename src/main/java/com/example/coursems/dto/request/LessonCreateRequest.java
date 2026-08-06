package com.example.coursems.dto.request;


import jakarta.validation.constraints.Min;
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
public class LessonCreateRequest {
    @NotBlank(message = "Tiêu đề bài học không được để trống")
    private String title;
    private String contentUrl;
    private String textContent;
    @NotNull(message = "Thứ tự bài học không được để trống")
    @Min(value = 1, message = "Thứ tự bài học (orderIndex) phải từ 1 trở lên")
    private Integer orderIndex;
}
