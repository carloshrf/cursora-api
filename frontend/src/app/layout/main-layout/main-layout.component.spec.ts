import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { AuthService } from '@auth0/auth0-angular';

import { MainLayoutComponent } from './main-layout.component';
import { AuthMeService } from '../../services/auth-me.service';
import { provideRouter  } from '@angular/router';

describe('MainLayoutComponent', () => {
  let component: MainLayoutComponent;
  let fixture: ComponentFixture<MainLayoutComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [MainLayoutComponent],
      providers: [
        provideRouter([]),
        {
          provide: AuthService,
          useValue: {
            isAuthenticated$: of(true),
            user$: of({
              name: 'Usuário de teste',
              email: 'teste@cursora.com',
            }),
            loginWithRedirect: jasmine.createSpy('loginWithRedirect'),
            logout: jasmine.createSpy('logout'),
          },
        },
        {
          provide: AuthMeService,
          useValue: {
            user$: of({
              userId: 'test-user',
              permissions: ['read:students', 'read:courses'],
            }),
          },
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(MainLayoutComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
