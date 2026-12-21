
package com.route.service.service.course;

import com.route.service.dto.course.CreateCourseRequest;
import com.route.service.dto.course.UpdateCourseRequest;
import com.route.service.dto.course.CourseListItemResponse;
import com.route.service.dto.course.CourseListResponse;
import com.route.service.dto.lesson.LessonDetailsResponse;
import com.route.service.dto.course.CourseDetailsResponse;
import com.route.service.entity.Course;
import com.route.service.entity.Tag;
import com.route.service.entity.User;
import com.route.service.enums.CourseLevel;
import com.route.service.enums.CourseStatus;
import com.route.service.enums.UserRole;
import com.route.service.repository.CourseRepository;
import com.route.service.repository.LessonRepository;
import com.route.service.repository.TagRepository;
import com.route.service.repository.UserRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final TagRepository tagRepository;
    private final LessonRepository lessonRepository;

    public CourseService(CourseRepository courseRepository,
                         UserRepository userRepository,
                         TagRepository tagRepository,
                         LessonRepository lessonRepository) {

        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.tagRepository = tagRepository;
        this.lessonRepository = lessonRepository;
    }

    // Create Course
    public Course createCourse(CreateCourseRequest request) {

        if (courseRepository.existsByTitle(request.getTitle())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Course title already exists"
            );
        }

        User instructor = userRepository.findById(request.getInstructorId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Instructor not found"
                ));

        if (instructor.getRole() != UserRole.INSTRUCTOR) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Selected user is not an instructor"
            );
        }

        Course course = new Course();

        course.setTitle(request.getTitle());
        course.setDescription(request.getDescription());
        course.setLevel(request.getLevel());
        course.setInstructor(instructor);

        if (request.getPrerequisiteId() != null) {

            Course prerequisite = courseRepository.findById(request.getPrerequisiteId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Prerequisite course not found"
                    ));

            course.setPrerequisite(prerequisite);
        }

        if (request.getTagIds() != null && !request.getTagIds().isEmpty()) {

            List<Tag> tags = tagRepository.findAllById(request.getTagIds());

            if (tags.size() != request.getTagIds().size()) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "One or more tags not found"
                );
            }

            course.setTags(new HashSet<>(tags));
        }

        return courseRepository.save(course);
    }


    private static final Set<String> SORT_FIELDS = Set.of("title", "newest");

    // Get All Courses
    public CourseListResponse getAllCourses(
            int size,
            int page,
            String sort,
            String q,
            CourseLevel level,
            String tag
    ) {

        Page<Course> courses = getCoursesPage(
                size, page, sort, q, level, tag
        );

        List<CourseListItemResponse> items = courses.map(course -> {

            CourseListItemResponse response = new CourseListItemResponse();

            response.setId(course.getId());
            response.setTitle(course.getTitle());
            response.setDescription(course.getDescription());
            response.setLevel(course.getLevel());

            return response;

        }).getContent();

        return new CourseListResponse(
                items,
                courses.getNumber(),
                courses.getSize(),
                courses.getTotalElements(),
                courses.getTotalPages()
        );
    }


    // Get Courses
    private Page<Course> getCoursesPage(
            int size,
            int page,
            String sort,
            String q,
            CourseLevel level,
            String tag
    ) {

        Pageable pageable = PageRequest.of(page, size, getSort(sort));

        q = (q == null || q.isBlank()) ? null : q.trim();
        tag = (tag == null || tag.isBlank()) ? null : tag.trim();

        CourseStatus status = CourseStatus.PUBLISHED;

        if (q != null && level != null && tag != null) {
            return courseRepository
                    .findByStatusAndLevelAndTitleContainingIgnoreCaseAndTags_NameIgnoreCase(
                            status, level, q, tag, pageable);
        }

        if (q != null && level != null) {
            return courseRepository
                    .findByStatusAndLevelAndTitleContainingIgnoreCase(
                            status, level, q, pageable);
        }

        if (q != null && tag != null) {
            return courseRepository
                    .findByStatusAndTitleContainingIgnoreCaseAndTags_NameIgnoreCase(
                            status, q, tag, pageable);
        }

        if (level != null && tag != null) {
            return courseRepository
                    .findByStatusAndLevelAndTags_NameIgnoreCase(
                            status, level, tag, pageable);
        }

        if (q != null) {
            return courseRepository
                    .findByStatusAndTitleContainingIgnoreCase(status, q, pageable);
        }

        if (level != null) {
            return courseRepository
                    .findByStatusAndLevel(status, level, pageable);
        }

        if (tag != null) {
            return courseRepository
                    .findByStatusAndTags_NameIgnoreCase(status, tag, pageable);
        }

        return courseRepository.findByStatus(status, pageable);
    }


    private Sort getSort(String sort) {

        if (sort == null || !SORT_FIELDS.contains(sort.toLowerCase())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Sort must be title or newest"
            );
        }

        if (sort.equalsIgnoreCase("title")) {
            return Sort.by(Sort.Direction.ASC, "title")
                    .and(Sort.by("id"));
        }

        return Sort.by(Sort.Direction.DESC, "createdAt")
                .and(Sort.by("id"));
    }


    // Get Course By ID

    @Cacheable(value = "courses" , key = "#id")
    public CourseDetailsResponse getCourseById(Long id) {

        Course course = courseRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Course not found"
                ));

        CourseDetailsResponse response = new CourseDetailsResponse();

        response.setId(course.getId());
        response.setTitle(course.getTitle());
        response.setDescription(course.getDescription());
        response.setLevel(course.getLevel());
        response.setStatus(course.getStatus());

        response.setInstructorName(course.getInstructor().getFullName());

        response.setTags(
                course.getTags() == null
                        ? List.of()
                        : course.getTags().stream()
                        .map(Tag::getName)
                        .toList()
        );

        List<LessonDetailsResponse> lessons =
                course.getLessons().stream()
                        .map(lesson -> {
                            LessonDetailsResponse lessonResponse =
                                    new LessonDetailsResponse();

                            lessonResponse.setId(lesson.getId());
                            lessonResponse.setTitle(lesson.getLessonTitle());
                            lessonResponse.setContent(lesson.getContent());
                            lessonResponse.setOrderIndex(lesson.getOrderIndex());
                            lessonResponse.setDurationMinutes(lesson.getDurationMinutes());

                            return lessonResponse;
                        })
                        .toList();

        response.setLessons(lessons);

        return response;
    }
    // Update Course
    public Course updateCourse(Long id, UpdateCourseRequest request) {

        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Course not found"
                ));

        checkCourseOwnership(course);

        if (course.getStatus() == CourseStatus.ARCHIVED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Archived course cannot be updated"
            );
        }

        if (courseRepository.existsByTitleAndIdNot(request.getTitle(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Course title already exists"
            );
        }

        course.setTitle(request.getTitle());
        course.setDescription(request.getDescription());
        course.setLevel(request.getLevel());

        if (request.getPrerequisiteId() != null) {

            Course prerequisite = courseRepository.findById(request.getPrerequisiteId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Prerequisite course not found"
                    ));

            if (prerequisite.getId().equals(id)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Course cannot be its own prerequisite"
                );
            }

            course.setPrerequisite(prerequisite);

        } else {
            course.setPrerequisite(null);
        }

        if (request.getTagIds() != null) {

            List<Tag> tags = tagRepository.findAllById(request.getTagIds());

            if (tags.size() != request.getTagIds().size()) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "One or more tags not found"
                );
            }

            course.setTags(new HashSet<>(tags));
        }

        course.setUpdatedAt(LocalDateTime.now());

        return courseRepository.save(course);
    }

    //    publish course
    public Course publishCourse(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(
                        () -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Course not found"
                        )
                );
        checkCourseOwnership(course);
        if (course.getStatus() != CourseStatus.DRAFT) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only draft courses can be published"
            );
        }
        if (!lessonRepository.existsByCourseId(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Course must have at least one lesson before publishing"
            );
        }

        course.setStatus(CourseStatus.PUBLISHED);
        course.setUpdatedAt(LocalDateTime.now());

        return courseRepository.save(course);

    }

    //Archive course

    public Course archiveCourse(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(
                        ()->new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Course not found"
                        )
                );
        checkCourseOwnership(course);
        if (course.getStatus() != CourseStatus.PUBLISHED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only published courses can be archived"
            );
        }

        course.setStatus(CourseStatus.ARCHIVED);
        course.setUpdatedAt(LocalDateTime.now());
        return courseRepository.save(course);
    }


    // Delete Course
    public void deleteCourse(Long id) {

        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Course not found"
                ));

        checkCourseOwnership(course);

        if (lessonRepository.existsByCourseId(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete course because it has lessons"
            );
        }

        try {
            courseRepository.delete(course);
            courseRepository.flush();

        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete course because it has related data"
            );
        }
    }

    // Check Course Ownership
    private void checkCourseOwnership(Course course) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        if (currentUser.getRole() != UserRole.ADMIN &&
                !course.getInstructor().getId().equals(currentUser.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to modify this course"
            );
        }
    }
}
