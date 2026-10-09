/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { TranslateTextPipe } from 'e-voting-libraries-ui-kit';
import { MockPipe } from 'ng-mocks';
import { ContentElementStepComponent } from './content-element-step.component';

describe('EventElementStepComponent', () => {
    let component: ContentElementStepComponent;
    let fixture: ComponentFixture<ContentElementStepComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [ContentElementStepComponent, MockPipe(TranslateTextPipe)],
        }).compileComponents();

        fixture = TestBed.createComponent(ContentElementStepComponent);
        component = fixture.componentInstance;
    });

    it('should create the component when index and element are provided', () => {
        fixture.componentRef.setInput('index', 0);
        fixture.componentRef.setInput('element', {} as any);
        fixture.detectChanges();
        expect(component).toBeTruthy();
    });

    it('should throw if element input is missing', () => {
        fixture.componentRef.setInput('index', 0);
        expect(() => fixture.detectChanges()).toThrow();
    });
});
