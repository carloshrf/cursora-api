import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import type { Student } from './student.service';

export interface Course {
  id: string;
  name: string;
  description: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface CourseListItem extends Course {
  studentsCount: number;
}

export interface CourseRequest {
  name: string;
  description: string | null;
}

@Injectable({
  providedIn: 'root',
})
export class CourseService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = `${environment.API_URL}/courses`;

  findAll(): Observable<CourseListItem[]> {
    return this.http.get<CourseListItem[]>(this.apiUrl);
  }

  findById(id: string): Observable<Course> {
    return this.http.get<Course>(`${this.apiUrl}/${id}`);
  }

  findStudentsByCourseId(courseId: string): Observable<Student[]> {
    return this.http.get<Student[]>(`${this.apiUrl}/${courseId}/students`);
  }

  create(course: CourseRequest): Observable<Course> {
    return this.http.post<Course>(this.apiUrl, course);
  }

  update(id: string, course: CourseRequest): Observable<Course> {
    return this.http.put<Course>(`${this.apiUrl}/${id}`, course);
  }

  delete(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
