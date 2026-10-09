/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { NgTemplateOutlet } from '@angular/common';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { IconComponent } from '@vp/shared-ui-components';
import { ContentElementAlertComponent } from './content-element-alert.component';

describe('ContentElementAlertComponent', () => {
    let component: ContentElementAlertComponent;
    let fixture: ComponentFixture<ContentElementAlertComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [ContentElementAlertComponent, IconComponent, NgTemplateOutlet],
        }).compileComponents();

        fixture = TestBed.createComponent(ContentElementAlertComponent);
        component = fixture.componentInstance;
    });

    it('should create the component', () => {
        expect(component).toBeTruthy();
    });

    it('renders the info level', () => {
        fixture.componentRef.setInput('level', 'info');
        fixture.detectChanges();
        const alert = fixture.nativeElement.querySelector('div.alert');
        expect(alert).toBeTruthy();
        expect(alert.classList).toContain('alert-primary');
    });

    it('renders the warning level', () => {
        fixture.componentRef.setInput('level', 'warning');
        fixture.detectChanges();
        const alert = fixture.nativeElement.querySelector('div.alert');
        expect(alert).toBeTruthy();
        expect(alert.classList).toContain('alert-warning');
    });

    it('renders the error level', () => {
        fixture.componentRef.setInput('level', 'error');
        fixture.detectChanges();
        const alert = fixture.nativeElement.querySelector('div.alert');
        expect(alert).toBeTruthy();
        expect(alert.classList).toContain('alert-danger');
    });

    it('renders the success level', () => {
        fixture.componentRef.setInput('level', 'success');
        fixture.detectChanges();
        const alert = fixture.nativeElement.querySelector('div.alert');
        expect(alert).toBeTruthy();
        expect(alert.classList).toContain('alert-success');
    });
});
