import { inject } from '@angular/core';
import { CanActivateFn, Router, ActivatedRouteSnapshot } from '@angular/router';

export const roleGuard: CanActivateFn = (route: ActivatedRouteSnapshot) => {
  const router = inject(Router);
  const requiredRole = route.data['role'] as string;
  const userRole = localStorage.getItem('user_role');
  if (userRole !== requiredRole) {
    router.navigate(['/dashboard']);
    return false;
  }
  return true;
};
