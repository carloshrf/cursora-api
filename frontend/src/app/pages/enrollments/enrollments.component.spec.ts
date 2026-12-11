import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of } from 'rxjs';

import { EnrollmentsComponent } from './enrollments.component';
import { StudentService } from '../../services/student.service';
import { CourseService } from '../../services/course.service';
import { EnrollmentService } from '../../services/enrollment.service';
import { AuthMeService } from '../../services/auth-me.service';

describe('EnrollmentsComponent', () => {
  let component: EnrollmentsComponent;
  let fixture: ComponentFixture<EnrollmentsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [EnrollmentsComponent],
      providers: [
        {
          provide: StudentService,
          useValue: {
            findAll: () => of([]),
          },
        },
        {
          provide: CourseService,
          useValue: {
            findAll: () => of([]),
          },
        },
        {
          provide: EnrollmentService,
          useValue: {
            findByCourseId: () => of([]),
            create: () => of({}),
            delete: () => of({}),
          },
        },
        {
          provide: AuthMeService,
          useValue: {
            user$: of({
              userId: 'test-user',
              permissions: ['read:enrollments'],
            }),
          },
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(EnrollmentsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
