/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { MockPipe } from 'ng-mocks';
import { TranslatableText, TranslateTextPipe } from 'e-voting-libraries-ui-kit';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ContentElementEventStateComponent } from './content-element-event-state.component';

describe('ContentElementEventStateComponent', () => {
    let component: ContentElementEventStateComponent;
    let fixture: ComponentFixture<ContentElementEventStateComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [
                ContentElementEventStateComponent,
                MockPipe(TranslateTextPipe, (text: TranslatableText) => text?.DE ?? ''),
            ],
        }).compileComponents();

        fixture = TestBed.createComponent(ContentElementEventStateComponent);
        component = fixture.componentInstance;
    });

    it('should create the component', () => {
        expect(component).toBeTruthy();
    });

    it('renders a [br] block tag as a real line break instead of literal text', () => {
        fixture.componentRef.setInput('element', {
            phaseLevel: 'UPCOMING',
            text: { DE: 'Line one[br]Line two', FR: '', IT: '', RM: '' },
        } as any);
        fixture.detectChanges();

        const span = fixture.nativeElement.querySelector('span');
        expect(span.innerHTML).toBe('Line one<br>Line two');
    });
});
