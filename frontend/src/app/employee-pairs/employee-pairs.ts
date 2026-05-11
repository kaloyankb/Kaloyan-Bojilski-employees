import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { BestEmployeePairResponse } from './common-project-response.model';

@Injectable({
  providedIn: 'root'
})
export class EmployeePairsService {

  private readonly apiUrl = 'http://localhost:8080/employees/pairs';

  constructor(private http: HttpClient) {}

  uploadCsv(file: File): Observable<BestEmployeePairResponse> {
    return this.http.post<BestEmployeePairResponse>(
      this.apiUrl,
      file,
      {
        headers: {
          'Content-Type': 'text/csv',
          'Accept': 'application/json'
        }
      }
    );
  }
}