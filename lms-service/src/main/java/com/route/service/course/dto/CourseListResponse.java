package com.route.service.course.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;




@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class CourseListResponse {
    private List<CourseListItemResponse> items;
    private int page;
    private int size;
    private long totalItems;
    private int totalPages;
}
