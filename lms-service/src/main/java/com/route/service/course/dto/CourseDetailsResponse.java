package com.route.service.course.dto;

import com.route.service.lesson.dto.LessonDetailsResponse;
import com.route.service.course.entity.Course;
import com.route.service.tag.entity.Tag;
import com.route.service.course.enums.CourseLevel;
import com.route.service.course.enums.CourseStatus;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
public class CourseDetailsResponse implements Serializable {

    private Long id;
    private String title;
    private String description;
    private CourseLevel level;
    private CourseStatus status;

    private String instructorName;

    private List<String> tags;

    private List<LessonDetailsResponse> lessons;


    public static CourseDetailsResponse from(Course course) {
        CourseDetailsResponse response = new CourseDetailsResponse();

        response.setId(course.getId());
        response.setTitle(course.getTitle());
        response.setDescription(course.getDescription());
        response.setLevel(course.getLevel());
        response.setStatus(course.getStatus());
        response.setInstructorName(course.getInstructor().getFullName());

        response.setTags(
                course.getTags().stream()
                        .map(Tag::getName)
                        .toList()
        );

        response.setLessons(
                course.getLessons().stream()
                        .map(LessonDetailsResponse::from)
                        .toList()
        );

        return response;
    }
}
