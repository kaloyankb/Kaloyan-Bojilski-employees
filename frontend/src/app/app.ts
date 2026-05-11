import { Component } from '@angular/core';
import { EmployeePairsUploadComponent } from './employee-pairs/employee-pairs-upload/employee-pairs-upload';

@Component({
  selector: 'app-root',
  imports: [EmployeePairsUploadComponent],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
}