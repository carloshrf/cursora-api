import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { forkJoin } from 'rxjs';

import { AuthMeService } from '../../services/auth-me.service';

import {
  CourseListItem,
  CourseRequest,
  CourseService,
} from '../../services/course.service';

import { Student, StudentService } from '../../services/student.service';

import {
  Enrollment,
  EnrollmentService,
} from '../../services/enrollment.service';

@Component({
  selector: 'app-courses',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './courses.component.html',
  styleUrl: './courses.component.css',
})
export class CoursesComponent implements OnInit {
  private readonly courseService = inject(CourseService);
  private readonly studentService = inject(StudentService);
  private readonly enrollmentService = inject(EnrollmentService);
  private readonly authMeService = inject(AuthMeService);

  permissions: string[] = [];

  hasPermission(permission: string): boolean {
    return this.permissions.includes(permission);
  }

  courses: CourseListItem[] = [];
  loading = false;
  errorMessage = '';

  // apenas para visualização dos alunos do curso
  selectedCourse: CourseListItem | null = null;
  students: Student[] = [];
  availableStudents: Student[] = [];
  enrollmentsByStudentId: Record<string, Enrollment> = {};

  loadingStudents = false;
  studentsErrorMessage = '';

  // form de matrícula
  selectedStudentId = '';
  enrolling = false;
  enrollmentErrorMessage = '';

  // form de cursos
  showForm = false;
  saving = false;
  formError = '';

  editingCourseId: string | null = null;

  courseForm: CourseRequest = {
    name: '',
    description: null,
  };

  ngOnInit(): void {
    this.loadCourses();

    this.authMeService.user$.subscribe({
      next: (user) => {
        this.permissions = user.permissions ?? [];
      },
      error: (error) => {
        console.error('Erro ao carregar permissões:', error);
      },
    });
  }

  loadCourses(): void {
    this.loading = true;
    this.errorMessage = '';

    this.courseService.findAll().subscribe({
      next: (courses) => {
        this.courses = courses;

        if (this.selectedCourse) {
          this.selectedCourse =
            courses.find((course) => course.id === this.selectedCourse?.id) ??
            null;
        }

        this.loading = false;
      },
      error: (error) => {
        console.error('Erro ao carregar cursos:', error);
        this.errorMessage = 'Não foi possível carregar os cursos.';
        this.loading = false;
      },
    });
  }

  viewStudents(course: CourseListItem): void {
    if (this.selectedCourse?.id === course.id) {
      this.closeStudents();
      return;
    }

    this.selectedCourse = course;
    this.loadStudents(course);
  }

  reloadStudents(): void {
    if (this.selectedCourse) {
      this.loadStudents(this.selectedCourse);
    }
  }

  private loadStudents(course: CourseListItem): void {
    this.students = [];
    this.availableStudents = [];
    this.enrollmentsByStudentId = {};

    this.studentsErrorMessage = '';
    this.enrollmentErrorMessage = '';
    this.selectedStudentId = '';
    this.loadingStudents = true;

    forkJoin({
      students: this.courseService.findStudentsByCourseId(course.id),
      allStudents: this.studentService.findAll(),
      enrollments: this.enrollmentService.findByCourseId(course.id),
    }).subscribe({
      next: ({ students, allStudents, enrollments }) => {
        if (this.selectedCourse?.id !== course.id) {
          return;
        }

        this.students = students;

        // apenas alunos que ainda não estão matriculados no curso
        this.availableStudents = allStudents.filter(
          (student) => !students.some((enrolled) => enrolled.id === student.id),
        );

        // mostra cada aluno à sua matrícula para permitir a exclusão
        this.enrollmentsByStudentId = Object.fromEntries(
          enrollments.map((enrollment) => [enrollment.studentId, enrollment]),
        );

        this.loadingStudents = false;
      },
      error: (error) => {
        if (this.selectedCourse?.id !== course.id) {
          return;
        }

        console.error('Erro ao carregar alunos do curso:', error);

        this.studentsErrorMessage =
          'Não foi possível carregar os alunos deste curso.';

        this.loadingStudents = false;
      },
    });
  }

  closeStudents(): void {
    this.selectedCourse = null;
    this.students = [];
    this.availableStudents = [];
    this.enrollmentsByStudentId = {};

    this.selectedStudentId = '';
    this.enrollmentErrorMessage = '';
    this.studentsErrorMessage = '';
    this.loadingStudents = false;
  }

  saveEnrollment(): void {
    if (!this.selectedCourse || !this.selectedStudentId) {
      this.enrollmentErrorMessage = 'Selecione um aluno.';
      return;
    }

    this.enrolling = true;
    this.enrollmentErrorMessage = '';

    const course = this.selectedCourse;

    this.enrollmentService
      .create({
        studentId: this.selectedStudentId,
        courseId: course.id,
      })
      .subscribe({
        next: () => {
          this.enrolling = false;
          this.selectedStudentId = '';

          this.loadCourses();
          this.loadStudents(course);
        },
        error: (error) => {
          console.error('Erro ao realizar matrícula:', error);

          this.enrollmentErrorMessage =
            error.status === 409
              ? 'Este aluno já está matriculado neste curso.'
              : error.error?.message || 'Erro ao realizar matrícula.';

          this.enrolling = false;
        },
      });
  }

  deleteEnrollment(enrollment: Enrollment): void {
    const confirmed = window.confirm(
      `Deseja realmente excluir a matrícula de ${enrollment.studentName} no curso ${enrollment.courseName}?`,
    );

    if (!confirmed) {
      return;
    }

    const course = this.selectedCourse;

    this.enrollmentService.delete(enrollment.id).subscribe({
      next: () => {
        this.loadCourses();

        if (course) {
          this.loadStudents(course);
        }
      },
      error: (error) => {
        console.error('Erro ao excluir matrícula:', error);

        window.alert(error.error?.message || 'Erro ao excluir a matrícula.');
      },
    });
  }

  openForm(): void {
    this.editingCourseId = null;
    this.courseForm = { name: '', description: null };
    this.formError = '';
    this.showForm = true;
  }

  editCourse(course: CourseListItem): void {
    this.editingCourseId = course.id;

    this.courseForm = {
      name: course.name,
      description: course.description,
    };

    this.formError = '';
    this.showForm = true;
  }

  closeForm(): void {
    this.showForm = false;
    this.editingCourseId = null;
    this.formError = '';
  }

  saveCourse(): void {
    if (!this.courseForm.name.trim()) {
      this.formError = 'Informe o nome do curso.';
      return;
    }

    this.saving = true;
    this.formError = '';

    const request: CourseRequest = {
      name: this.courseForm.name.trim(),
      description: this.courseForm.description?.trim() || null,
    };

    const request$ = this.editingCourseId
      ? this.courseService.update(this.editingCourseId, request)
      : this.courseService.create(request);

    request$.subscribe({
      next: () => {
        this.saving = false;
        this.closeForm();
        this.loadCourses();
      },
      error: (error) => {
        console.error('Erro ao salvar curso:', error);

        this.formError =
          error.error?.message || 'Não foi possível salvar o curso.';

        this.saving = false;
      },
    });
  }

  deleteCourse(course: CourseListItem): void {
    const confirmed = window.confirm(
      `Tem certeza que deseja excluir o curso "${course.name}"?`,
    );

    if (!confirmed) {
      return;
    }

    this.courseService.delete(course.id).subscribe({
      next: () => {
        this.loadCourses();
      },
      error: (error) => {
        console.error('Erro ao excluir curso:', error);

        window.alert(
          error.error?.message || 'Não foi possível excluir o curso.',
        );
      },
    });
  }
}
