import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { forkJoin, of } from 'rxjs';
import { map, switchMap } from 'rxjs/operators';

import { StudentService, Student } from '../../services/student.service';
import { CourseService, Course } from '../../services/course.service';
import { AuthMeService } from '../../services/auth-me.service';
import {
  EnrollmentService,
  Enrollment,
} from '../../services/enrollment.service';

@Component({
  selector: 'app-enrollments',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './enrollments.component.html',
  styleUrl: './enrollments.component.css',
})
export class EnrollmentsComponent implements OnInit {
  private readonly studentService = inject(StudentService);
  private readonly courseService = inject(CourseService);
  private readonly enrollmentService = inject(EnrollmentService);
  private readonly authMeService = inject(AuthMeService);

  permissions: string[] = [];

  hasPermission(permission: string): boolean {
    return this.permissions.includes(permission);
  }

  students: Student[] = [];
  courses: Course[] = [];
  enrollments: Enrollment[] = [];

  loading = false;
  saving = false;
  errorMessage = '';
  formError = '';
  showForm = false;

  enrollmentForm = {
    studentId: '',
    courseId: '',
  };

  ngOnInit(): void {
    this.loadData();

    this.authMeService.user$.subscribe({
      next: (user) => {
        this.permissions = user.permissions ?? [];
      },
      error: (error) => {
        console.error('Erro ao carregar permissões:', error);
      },
    });
  }

  loadData(): void {
    this.loading = true;
    this.errorMessage = '';

    forkJoin({
      students: this.studentService.findAll(),
      courses: this.courseService.findAll(),
    })
      .pipe(
        switchMap(({ students, courses }) => {
          this.students = students;
          this.courses = courses;

          if (courses.length === 0) {
            return of([] as Enrollment[]);
          }

          return forkJoin(
            courses.map((course) =>
              this.enrollmentService.findByCourseId(course.id),
            ),
          ).pipe(map((results) => results.flat()));
        }),
      )
      .subscribe({
        next: (enrollments) => {
          this.enrollments = enrollments;
          this.loading = false;
        },
        error: () => {
          this.errorMessage = 'Erro ao carregar os dados das matrículas.';
          this.loading = false;
        },
      });
  }

  openForm(): void {
    this.enrollmentForm = {
      studentId: '',
      courseId: '',
    };

    this.formError = '';
    this.showForm = true;
  }

  closeForm(): void {
    this.showForm = false;
    this.formError = '';
  }

  saveEnrollment(): void {
    if (!this.enrollmentForm.studentId || !this.enrollmentForm.courseId) {
      this.formError = 'Selecione um aluno e um curso.';
      return;
    }

    this.saving = true;
    this.formError = '';

    this.enrollmentService.create(this.enrollmentForm).subscribe({
      next: () => {
        this.saving = false;
        this.closeForm();
        this.loadData();
      },
      error: (error) => {
        this.saving = false;

        this.formError =
          error.status === 409
            ? 'Este aluno já está matriculado neste curso.'
            : 'Erro ao realizar matrícula.';
      },
    });
  }

  deleteEnrollment(enrollment: Enrollment): void {
    const confirmed = window.confirm(
      `Deseja realmente excluir a matrícula de ${enrollment.studentName} no curso ${enrollment.courseName}?`,
    );

    if (!confirmed) return;

    this.enrollmentService.delete(enrollment.id).subscribe({
      next: () => this.loadData(),
      error: () => {
        window.alert('Erro ao excluir a matrícula.');
      },
    });
  }
}
