import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuthMeService } from '../../services/auth-me.service';
import {
  Student,
  StudentRequest,
  StudentService,
} from '../../services/student.service';

@Component({
  selector: 'app-students',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './students.component.html',
  styleUrl: './students.component.css',
})
export class StudentsComponent implements OnInit {
  private readonly studentService = inject(StudentService);
  private readonly authMeService = inject(AuthMeService);

  permissions: string[] = [];

  hasPermission(permission: string): boolean {
    return this.permissions.includes(permission);
  }

  students: Student[] = [];
  loading = false;
  errorMessage = '';

  showForm = false;
  saving = false;
  formError = '';

  editingStudentId: string | null = null;

  studentForm: StudentRequest = {
    name: '',
    email: '',
  };

  ngOnInit(): void {
    this.loadStudents();

    this.authMeService.user$.subscribe({
      next: (user) => {
        this.permissions = user.permissions ?? [];
      },
      error: (error) => {
        console.error('Erro ao carregar permissões:', error);
      },
    });
  }

  loadStudents(): void {
    this.loading = true;
    this.errorMessage = '';

    this.studentService.findAll().subscribe({
      next: (students) => {
        this.students = students;
        this.loading = false;
      },
      error: (error) => {
        console.error('Erro ao carregar alunos:', error);
        this.errorMessage = 'Não foi possível carregar os alunos.';
        this.loading = false;
      },
    });
  }

  openForm(): void {
    this.editingStudentId = null;
    this.studentForm = { name: '', email: '' };
    this.formError = '';
    this.showForm = true;
  }

  editStudent(student: Student): void {
    this.editingStudentId = student.id;

    this.studentForm = {
      name: student.name,
      email: student.email,
    };

    this.formError = '';
    this.showForm = true;
  }

  closeForm(): void {
    this.showForm = false;
    this.editingStudentId = null;
    this.formError = '';
  }

  saveStudent(): void {
    if (!this.studentForm.name.trim() || !this.studentForm.email.trim()) {
      this.formError = 'Preencha o nome e o e-mail.';
      return;
    }

    this.saving = true;
    this.formError = '';

    const request: StudentRequest = {
      name: this.studentForm.name.trim(),
      email: this.studentForm.email.trim(),
    };

    const request$ = this.editingStudentId
      ? this.studentService.update(this.editingStudentId, request)
      : this.studentService.create(request);

    request$.subscribe({
      next: () => {
        this.saving = false;
        this.closeForm();
        this.loadStudents();
      },
      error: (error) => {
        console.error('Erro ao salvar aluno:', error);

        this.formError =
          error.error?.message || 'Não foi possível salvar o aluno.';

        this.saving = false;
      },
    });
  }

  deleteStudent(student: Student): void {
    const confirmed = window.confirm(
      `Tem certeza que deseja excluir o aluno "${student.name}"?`,
    );

    if (!confirmed) {
      return;
    }

    this.studentService.delete(student.id).subscribe({
      next: () => {
        this.loadStudents();
      },
      error: (error) => {
        console.error('Erro ao excluir aluno:', error);

        alert(error.error?.message || 'Não foi possível excluir o aluno.');
      },
    });
  }
}
