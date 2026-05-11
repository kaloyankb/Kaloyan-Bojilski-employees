import { Component, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { EmployeePairsService } from '../employee-pairs';
import { BestEmployeePairResponse } from '../common-project-response.model';

@Component({
  selector: 'app-employee-pairs-upload',
  imports: [CommonModule],
  templateUrl: './employee-pairs-upload.html',
  styleUrl: './employee-pairs-upload.css'
})
export class EmployeePairsUploadComponent {
  selectedFile: File | null = null;
  result: BestEmployeePairResponse | null = null;
  errorMessage = '';
  isLoading = false;

  constructor(
    private employeePairsService: EmployeePairsService,
    private changeDetectorRef: ChangeDetectorRef
  ) {}

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;

    if (!input.files || input.files.length === 0) {
      this.selectedFile = null;
      return;
    }

    this.result = null;
    this.selectedFile = input.files[0];
    this.errorMessage = '';
  }

  uploadFile(): void {
  console.log('uploadFile() called');

  if (!this.selectedFile) {
    console.log('No selected file');
    this.errorMessage = 'Please select a CSV file first.';
    return;
  }

  console.log('Selected file:', this.selectedFile.name, this.selectedFile.size);

  this.isLoading = true;
  this.errorMessage = '';
  this.result = null;

  this.employeePairsService.uploadCsv(this.selectedFile).subscribe({
    next: (response) => {
      console.log('Backend response:', response);

      this.result = response;
      this.isLoading = false;

      this.changeDetectorRef.detectChanges();
    },
    error: (error) => {
      console.error('ERROR response:', error);
      
      this.errorMessage = 'Failed to process CSV file. ' + (error.error?.error ?? '');      
      this.isLoading = false;
      this.changeDetectorRef.detectChanges();
    },
    complete: () => {
      console.log('COMPLETE');
    }
  });
}
}