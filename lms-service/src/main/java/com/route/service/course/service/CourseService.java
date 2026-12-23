
package com.route.service.course.service;

import com.route.service.course.dto.CreateCourseRequest;
import com.route.service.course.dto.UpdateCourseRequest;
import com.route.service.course.dto.CourseListItemResponse;
import com.route.service.course.dto.CourseListResponse;
import com.route.service.course.dto.CourseDetailsResponse;
import com.route.service.course.entity.Course;
import com.route.service.course.repository.CourseRepository;
import com.route.service.tag.entity.Tag;
import com.route.service.user.entity.User;
import com.route.service.course.enums.CourseLevel;
import com.route.service.course.enums.CourseStatus;
import com.route.service.user.enums.UserRole;
import com.route.service.lesson.repository.LessonRepository;
import com.route.service.tag.repository.TagRepository;
import com.route.service.user.repository.UserRepository;
import org.springframework.cache.annotation.CacheEvict;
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

        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        User instructor = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        if (instructor.getRole() != UserRole.INSTRUCTOR) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only instructors can create courses"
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

        Set<Tag> tags = new HashSet<>();

        if (request.getTagNames() != null) {

            for (String tagName : request.getTagNames()) {

                String name = tagName.trim();

                Tag tag = tagRepository.findByNameIgnoreCase(name)
                        .orElseGet(() -> {
                            Tag newTag = new Tag();
                            newTag.setName(name);
                            return tagRepository.save(newTag);
                        });

                tags.add(tag);
            }
        }

        course.setTags(tags);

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

        return CourseDetailsResponse.from(course);
    }

    // Update Course
    @CacheEvict(value = "courses" , key = "#id")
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

    //publish course
    @CacheEvict(value = "courses" , key = "#id")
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
    @CacheEvict(value = "courses" , key = "#id")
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
