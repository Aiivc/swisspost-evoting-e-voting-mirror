/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { DynamicHeadingComponent } from '@vp/shared-ui-components';
import { TranslatableText, TranslateTextPipe } from 'e-voting-libraries-ui-kit';
import { MockComponent, MockPipe } from 'ng-mocks';
import { ContentElementHeadingComponent } from './content-element-heading.component';

describe('ContentElementHeadingComponent', () => {
    let component: ContentElementHeadingComponent;
    let fixture: ComponentFixture<ContentElementHeadingComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [
                ContentElementHeadingComponent,
                MockComponent(DynamicHeadingComponent),
                MockPipe(TranslateTextPipe, (text: TranslatableText) => text?.DE ?? ''),
            ],
        }).compileComponents();

        fixture = TestBed.createComponent(ContentElementHeadingComponent);
        component = fixture.componentInstance;
    });

    it('creates the component when element is provided', () => {
        fixture.componentRef.setInput('element', {
            heading: 'Title',
            level: 2,
        } as any);
        fixture.detectChanges();
        expect(component).toBeTruthy();
    });

    it('throws an error if element is undefined', () => {
        fixture.componentRef.setInput('element', undefined);
        expect(() => fixture.detectChanges()).toThrow();
    });

    it('handles a heading with a specific level', () => {
        fixture.componentRef.setInput('element', {
            heading: 'Level 3 Title',
            level: 3,
        } as any);
        fixture.detectChanges();
        expect(component.element().level).toBe(3);
    });

    it('handles the minimum heading level', () => {
        fixture.componentRef.setInput('element', {
            heading: 'Title',
            level: 1,
        } as any);
        fixture.detectChanges();
        expect(component.element().level).toBe(1);
    });

    it('handles the maximum heading level', () => {
        fixture.componentRef.setInput('element', {
            heading: 'Title',
            level: 6,
        } as any);
        fixture.detectChanges();
        expect(component.element().level).toBe(6);
    });

    it('renders a [ul][li] block tag as real markup instead of literal text', () => {
        fixture.componentRef.setInput('element', {
            level: 2,
            text: { DE: '[ul][li]item[/li][/ul]', FR: '', IT: '', RM: '' },
        } as any);
        fixture.detectChanges();

        const span = fixture.nativeElement.querySelector('span');
        expect(span.innerHTML).toBe('<ul><li>item</li></ul>');
    });
});
