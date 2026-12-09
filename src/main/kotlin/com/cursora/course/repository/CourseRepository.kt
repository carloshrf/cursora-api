package com.cursora.course.repository

import com.cursora.course.domain.Course
import io.quarkus.hibernate.orm.panache.kotlin.PanacheRepositoryBase
import jakarta.enterprise.context.ApplicationScoped
import java.util.UUID

@ApplicationScoped
class CourseRepository : PanacheRepositoryBase<Course, UUID>