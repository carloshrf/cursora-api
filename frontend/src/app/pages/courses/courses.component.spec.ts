import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of } from 'rxjs';

import { CoursesComponent } from './courses.component';

import { CourseService } from '../../services/course.service';
import { StudentService } from '../../services/student.service';
import { EnrollmentService } from '../../services/enrollment.service';
import { AuthMeService } from '../../services/auth-me.service';

describe('CoursesComponent', () => {
  let component: CoursesComponent;
  let fixture: ComponentFixture<CoursesComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CoursesComponent],
      providers: [
        {
          provide: CourseService,
          useValue: {
            findAll: () => of([]),
            findStudentsByCourseId: () => of([]),
            create: () => of({}),
            update: () => of({}),
            delete: () => of(undefined),
          },
        },
        {
          provide: StudentService,
          useValue: {
            findAll: () => of([]),
          },
        },
        {
          provide: EnrollmentService,
          useValue: {
            findByCourseId: () => of([]),
            create: () => of({}),
            delete: () => of(undefined),
          },
        },
        {
          provide: AuthMeService,
          useValue: {
            user$: of({
              userId: 'test-user',
              permissions: ['read:courses'],
            }),
          },
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(CoursesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
