import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { catchError, map, of } from 'rxjs';
import { AuthMeService } from '../services/auth-me.service';

export const permissionGuard: CanActivateFn = (route) => {
  const authMeService = inject(AuthMeService);
  const router = inject(Router);

  const requiredPermission = route.data['permission'] as string;

  if (!requiredPermission) {
    return router.createUrlTree(['/students']);
  }

  return authMeService.user$.pipe(
    map((user) =>
      user.permissions?.includes(requiredPermission)
        ? true
        : router.createUrlTree(['/students']),
    ),
    catchError(() => of(router.createUrlTree(['/login']))),
  );
};
