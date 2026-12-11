import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '@auth0/auth0-angular';
import { AuthMeService } from '../services/auth-me.service';
import { catchError, map, of, switchMap, take } from 'rxjs';

export const landingGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const authMeService = inject(AuthMeService);
  const router = inject(Router);

  return auth.isAuthenticated$.pipe(
    take(1),
    switchMap((isAuthenticated) => {
      if (!isAuthenticated) {
        return of(router.createUrlTree(['/login']));
      }

      return authMeService.user$.pipe(
        take(1),
        map((user) => {
          const permissions = user.permissions ?? [];

          if (permissions.includes('read:students')) {
            return router.createUrlTree(['/students']);
          }

          if (permissions.includes('read:courses')) {
            return router.createUrlTree(['/courses']);
          }

          if (permissions.includes('read:enrollments')) {
            return router.createUrlTree(['/enrollments']);
          }

          if (permissions.includes('read:audit')) {
            return router.createUrlTree(['/audit']);
          }

          return router.createUrlTree(['/login']);
        }),
        catchError(() => of(router.createUrlTree(['/login']))),
      );
    }),
  );
};
