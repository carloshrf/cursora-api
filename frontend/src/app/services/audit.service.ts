import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

export interface AuditEvent {
  id: string;
  entityType: 'STUDENT' | 'COURSE' | 'ENROLLMENT';
  entityId: string;
  description: string;
  action: 'CREATE' | 'UPDATE' | 'DELETE';
  timestamp: string;
  userId: string;
}

@Injectable({
  providedIn: 'root',
})
export class AuditService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = `${environment.API_URL}/audit`;

  findAll(): Observable<AuditEvent[]> {
    return this.http.get<AuditEvent[]>(this.apiUrl);
  }
}
