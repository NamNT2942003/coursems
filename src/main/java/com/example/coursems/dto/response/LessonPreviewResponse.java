package com.example.coursems.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LessonPreviewResponse {
    private Long lessonId;
    private String title;
    private String contentPreview;
    private String contentUrl;
    private Integer orderIndex;
}
