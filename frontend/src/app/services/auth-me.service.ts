import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { shareReplay } from 'rxjs';
import { environment } from '../../environments/environment';

export interface AuthMe {
  userId: string;
  permissions: string[];
}

@Injectable({
  providedIn: 'root',
})
export class AuthMeService {
  private readonly http = inject(HttpClient);

  private readonly apiUrl = `${environment.API_URL}/auth/me`;

  readonly user$ = this.http.get<AuthMe>(this.apiUrl).pipe(shareReplay(1));
}
