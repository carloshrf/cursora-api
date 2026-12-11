import { Routes } from '@angular/router';
import { AuthGuard } from '@auth0/auth0-angular';

import { MainLayoutComponent } from './layout/main-layout/main-layout.component';
import { LoginComponent } from './pages/login/login.component';

import { StudentsComponent } from './pages/students/students.component';
import { CoursesComponent } from './pages/courses/courses.component';
import { EnrollmentsComponent } from './pages/enrollments/enrollments.component';
import { AuditComponent } from './pages/audit/audit.component';

import { permissionGuard } from './guards/permission.guard';
import { landingGuard } from './guards/landing.guard';

export const routes: Routes = [
  {
    path: 'login',
    component: LoginComponent,
  },
  {
    path: '',
    canActivate: [landingGuard],
    pathMatch: 'full',
    children: [],
  },
  {
    path: '',
    component: MainLayoutComponent,
    canActivate: [AuthGuard],
    children: [
      {
        path: 'students',
        component: StudentsComponent,
        canActivate: [permissionGuard],
        data: { permission: 'read:students' },
      },
      {
        path: 'courses',
        component: CoursesComponent,
        canActivate: [permissionGuard],
        data: { permission: 'read:courses' },
      },
      {
        path: 'enrollments',
        component: EnrollmentsComponent,
        canActivate: [permissionGuard],
        data: { permission: 'read:enrollments' },
      },
      {
        path: 'audit',
        component: AuditComponent,
        canActivate: [permissionGuard],
        data: { permission: 'read:audit' },
      },
    ],
  },
  {
    path: '**',
    redirectTo: '',
  },
];
