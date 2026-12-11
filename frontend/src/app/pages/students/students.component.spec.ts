import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of } from 'rxjs';

import { StudentsComponent } from './students.component';
import { StudentService } from '../../services/student.service';
import { AuthMeService } from '../../services/auth-me.service';

describe('StudentsComponent', () => {
  let component: StudentsComponent;
  let fixture: ComponentFixture<StudentsComponent>;

  let studentServiceMock: jasmine.SpyObj<StudentService>;

  beforeEach(async () => {
    studentServiceMock = jasmine.createSpyObj('StudentService', [
      'findAll',
      'findById',
      'create',
      'update',
      'delete',
    ]);

    studentServiceMock.findAll.and.returnValue(of([]));

    const authMeServiceMock = {
      user$: of({
        userId: 'test-user',
        permissions: [
          'read:students',
          'create:students',
          'update:students',
          'delete:students',
        ],
      }),
    };

    await TestBed.configureTestingModule({
      imports: [StudentsComponent],
      providers: [
        {
          provide: StudentService,
          useValue: studentServiceMock,
        },
        {
          provide: AuthMeService,
          useValue: authMeServiceMock,
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(StudentsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load students on initialization', () => {
    expect(studentServiceMock.findAll).toHaveBeenCalled();
  });

  it('should receive user permissions', () => {
    expect(component.hasPermission('create:students')).toBeTrue();
    expect(component.hasPermission('delete:students')).toBeTrue();
  });
});
