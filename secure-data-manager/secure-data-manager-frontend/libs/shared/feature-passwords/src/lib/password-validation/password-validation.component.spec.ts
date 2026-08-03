/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {MockBoardMember, RandomArray} from '@sdm/shared-util-testing';
import {Subject} from 'rxjs';
import {PasswordValidationComponent} from './password-validation.component';

describe('PasswordValidationComponent', () => {
  let component: PasswordValidationComponent;
  let fixture: ComponentFixture<PasswordValidationComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PasswordValidationComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(PasswordValidationComponent);
    component = fixture.componentInstance;

    component.boardMembers = RandomArray(MockBoardMember, 2);
    component.isPasswordValid = new Subject<boolean>();
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should not validate a password when backup confirmation is required and not confirmed', () => {
    const passwordSet = jest.spyOn(component.passwordSet, 'emit');
    component.requireBackupConfirmation = true;
    component.backupConfirmed = false;
    component.password.setValue('Mock password');

    component.setPassword();

    expect(passwordSet).not.toHaveBeenCalled();
  });

  it('should validate a password when backup confirmation is required and confirmed', () => {
    const passwordSet = jest.spyOn(component.passwordSet, 'emit');
    component.requireBackupConfirmation = true;
    component.backupConfirmed = true;
    component.password.setValue('Mock password');

    component.setPassword();

    expect(passwordSet).toHaveBeenCalled();
  });

  it('should reset the backup confirmation after a successful validation', () => {
    component.requireBackupConfirmation = true;
    component.backupConfirmed = true;
    component.password.setValue('Mock password');

    component.setPassword();
    component.isPasswordValid.next(true);

    expect(component.backupConfirmed).toBe(false);
  });
});
