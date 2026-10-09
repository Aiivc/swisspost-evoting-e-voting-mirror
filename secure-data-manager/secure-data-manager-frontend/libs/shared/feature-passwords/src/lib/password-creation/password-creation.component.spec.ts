/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MockComponent } from 'ng-mocks';
import { PasswordCreationComponent } from './password-creation.component';
import { BoardMembersComponent } from '../board-members/board-members.component';
import { FormBuilder } from '@angular/forms';
import { PolicyComponent } from '@sdm/shared-ui-components';
import { MockBoardMember, provideTestTranslate, RandomArray } from '@sdm/shared-util-testing';
import { DebugElement } from '@angular/core';
import { PasswordValidators } from './password.validators';
import { By } from '@angular/platform-browser';
import { BoardMember } from '@sdm/shared-util-types';

describe('PasswordCreationComponent', () => {
    let component: PasswordCreationComponent;
    let fixture: ComponentFixture<PasswordCreationComponent>;

    let passwordForm: DebugElement;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [
                PasswordCreationComponent,
                MockComponent(BoardMembersComponent),
                MockComponent(PolicyComponent),
            ],
            providers: [FormBuilder, provideTestTranslate()],
        }).compileComponents();

        fixture = TestBed.createComponent(PasswordCreationComponent);
        component = fixture.componentInstance;

        fixture.componentRef.setInput('boardMembers', RandomArray(MockBoardMember, 3));

        // make password form valid
        component.password.setValue('Password');
        jest.spyOn(PasswordValidators, 'validate').mockReturnValue(null);
        jest.spyOn(PasswordValidators, 'confirm').mockReturnValue(null);

        fixture.detectChanges();

        passwordForm = fixture.debugElement.query(By.css('[data-test="form"]'));
    });

    function getPolicy(policy: string): DebugElement {
        return fixture.debugElement.query(By.css(`[data-test="policy-${policy}"]`));
    }

    function submitForm(): void {
        passwordForm.nativeElement.dispatchEvent(new Event('submit'));
    }

    it('should set an active member on init', () => {
        expect(component.activeMember).toBeTruthy();
    });

    it('should be on password step initially', () => {
        expect(component.step).toBe('password');
    });

    it('should advance to backup step when the form is submitted with valid data', () => {
        submitForm();

        expect(component.step).toBe('backup');
    });

    it('should not advance to backup step when the form is invalid', () => {
        component.passwordForm.setErrors({ invalid: true });

        component.advanceToBackup();

        expect(component.step).toBe('password');
    });

    it('should return to password step when back() is called', () => {
        component.step = 'backup';
        component.backupConfirmed = true;

        component.back();

        expect(component.step).toBe('password');
        expect(component.backupConfirmed).toBe(false);
    });

    it('should hide both passwords again when back() is called', () => {
        component.hidePassword = false;
        component.hideConfirmationPassword = false;
        component.step = 'backup';

        component.back();

        expect(component.hidePassword).toBe(true);
        expect(component.hideConfirmationPassword).toBe(true);
    });

    it('should preserve password value when going back to password step', () => {
        const password = 'MySecurePassword';
        component.password.setValue(password);
        component.step = 'backup';

        component.back();

        expect(component.password.value).toBe(password);
    });

    it('should set a password for the active member when confirm() is called with backup confirmed', () => {
        const activeMember = component.activeMember as BoardMember;
        const password = 'Mock password';

        component.password.setValue(password);
        component.step = 'backup';
        component.backupConfirmed = true;

        component.confirm();

        expect(component.passwords.get(activeMember.id)).toBe(password);
    });

    it('should not set a password when confirm() is called without backup confirmed', () => {
        const activeMember = component.activeMember as BoardMember;
        component.step = 'backup';
        component.backupConfirmed = false;

        component.confirm();

        expect(component.passwords.has(activeMember.id)).toBeFalsy();
    });

    it('should set another member as active member after confirm()', () => {
        const previousActiveMember = component.activeMember as BoardMember;
        component.step = 'backup';
        component.backupConfirmed = true;

        component.confirm();

        expect(component.activeMember).toBeTruthy();
        expect(previousActiveMember.id).not.toBe(component.activeMember?.id);
    });

    it('should reset the form after confirm()', () => {
        component.step = 'backup';
        component.backupConfirmed = true;

        component.confirm();

        expect(component.password.value).toBeFalsy();
        expect(component.backupConfirmed).toBe(false);
        expect(component.step).toBe('password');
    });

    it('should set the password policies has met if the password control is valid', () => {
        component.policies.forEach(policy => {
            expect(getPolicy(policy).componentInstance.isMet).toBeTruthy();
        });
    });

    it('should set the password policies has unmet if the password has the corresponding error', () => {
        component.policies.forEach(policy => {
            jest.spyOn(PasswordValidators, 'validate').mockReturnValue({ [policy]: true });

            component.password.updateValueAndValidity();
            fixture.detectChanges();

            expect(getPolicy(policy).componentInstance.isMet).toBeFalsy();
        });
    });

    it('should set the confirmation policy has met if the form is valid', () => {
        expect(getPolicy('confirmation').componentInstance.isMet).toBeTruthy();
    });

    it('should set the confirmation policy has unmet if the form is not valid', () => {
        jest.spyOn(PasswordValidators, 'confirm').mockReturnValue({ confirmation: true });

        component.passwordForm.updateValueAndValidity();
        fixture.detectChanges();

        expect(getPolicy('confirmation').componentInstance.isMet).toBeFalsy();
    });
});
