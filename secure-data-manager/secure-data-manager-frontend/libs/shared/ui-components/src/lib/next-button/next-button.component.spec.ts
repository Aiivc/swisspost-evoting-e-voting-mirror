/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { NextButtonComponent } from './next-button.component';
import { MockDirective, MockProvider } from 'ng-mocks';
import { RoutingService } from '@sdm/shared-ui-services';
import { provideTestTranslate } from '@sdm/shared-util-testing';
import { RouterLink } from '@angular/router';

describe('NextButtonComponent', () => {
    let component: NextButtonComponent;
    let fixture: ComponentFixture<NextButtonComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [NextButtonComponent, MockDirective(RouterLink)],
            providers: [provideTestTranslate(), MockProvider(RoutingService)],
        }).compileComponents();

        fixture = TestBed.createComponent(NextButtonComponent);
        component = fixture.componentInstance;
        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });
});
