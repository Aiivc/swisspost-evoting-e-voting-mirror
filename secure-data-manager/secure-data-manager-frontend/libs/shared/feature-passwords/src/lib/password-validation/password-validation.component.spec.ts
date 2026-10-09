/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideTranslateService } from '@ngx-translate/core';
import { MockBoardMember, RandomArray } from '@sdm/shared-util-testing';
import { Subject } from 'rxjs';
import { PasswordValidationComponent } from './password-validation.component';
import { BoardMember } from '@sdm/shared-util-types';

describe('PasswordValidationComponent', () => {
    let component: PasswordValidationComponent;
    let fixture: ComponentFixture<PasswordValidationComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [PasswordValidationComponent],
            providers: [provideTranslateService()],
        }).compileComponents();

        fixture = TestBed.createComponent(PasswordValidationComponent);
        component = fixture.componentInstance;

        fixture.componentRef.setInput('boardMembers', RandomArray(MockBoardMember, 2));
        component.isPasswordValid = new Subject<boolean>();
        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });

    it('should be on password step initially', () => {
        expect(component.step).toBe('password');
    });

    it('should emit passwordSet when setPassword() is called with a valid password', () => {
        const passwordSet = jest.spyOn(component.passwordSet, 'emit');
        component.password.setValue('Mock password');

        component.setPassword();

        expect(passwordSet).toHaveBeenCalled();
    });

    it('should not emit passwordSet when the password is invalid', () => {
        const passwordSet = jest.spyOn(component.passwordSet, 'emit');
        component.password.setValue('');

        component.setPassword();

        expect(passwordSet).not.toHaveBeenCalled();
    });

    it('should advance to backup step after successful validation when requireBackupConfirmation is true', () => {
        component.requireBackupConfirmation = true;
        component.password.setValue('Mock password');

        component.setPassword();
        component.isPasswordValid.next(true);

        expect(component.step).toBe('backup');
    });

    it('should register the password directly after successful validation when requireBackupConfirmation is false', () => {
        const activeMember = component.activeMember as BoardMember;
        component.requireBackupConfirmation = false;
        component.password.setValue('Mock password');

        component.setPassword();
        component.isPasswordValid.next(true);

        expect(component.passwords.get(activeMember.id)).toBe('Mock password');
        expect(component.step).toBe('password');
    });

    it('should return to password step when back() is called', () => {
        component.step = 'backup';
        component.backupConfirmed = true;

        component.back();

        expect(component.step).toBe('password');
        expect(component.backupConfirmed).toBe(false);
    });

    it('should hide the password again when back() is called', () => {
        component.hideConfirmationPassword = false;
        component.step = 'backup';

        component.back();

        expect(component.hideConfirmationPassword).toBe(true);
    });

    it('should preserve the password value when going back to password step', () => {
        const password = 'Mock password';
        component.password.setValue(password);
        component.step = 'backup';

        component.back();

        expect(component.password.value).toBe(password);
    });

    it('should register the password when confirmBackup() is called with backup confirmed', () => {
        const activeMember = component.activeMember as BoardMember;
        component.password.setValue('Mock password');
        component.step = 'backup';
        component.backupConfirmed = true;

        component.confirmBackup();

        expect(component.passwords.get(activeMember.id)).toBe('Mock password');
    });

    it('should not register the password when confirmBackup() is called without backup confirmed', () => {
        const activeMember = component.activeMember as BoardMember;
        component.step = 'backup';
        component.backupConfirmed = false;

        component.confirmBackup();

        expect(component.passwords.has(activeMember.id)).toBeFalsy();
    });

    it('should reset state after confirmBackup()', () => {
        component.password.setValue('Mock password');
        component.step = 'backup';
        component.backupConfirmed = true;

        component.confirmBackup();

        expect(component.password.value).toBeFalsy();
        expect(component.step).toBe('password');
        expect(component.backupConfirmed).toBe(false);
    });
});
