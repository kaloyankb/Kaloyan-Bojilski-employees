import { ComponentFixture, TestBed } from '@angular/core/testing';

import { EmployeePairsUploadComponent } from './employee-pairs-upload';

describe('EmployeePairsUpload', () => {
  let component: EmployeePairsUploadComponent;
  let fixture: ComponentFixture<EmployeePairsUploadComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [EmployeePairsUploadComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(EmployeePairsUploadComponent);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
