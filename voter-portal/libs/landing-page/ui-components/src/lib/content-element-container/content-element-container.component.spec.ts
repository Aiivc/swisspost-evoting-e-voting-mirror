/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ContainerContentElement } from '@vp/landing-page-utils-types';
import { TranslateTextPipe } from 'e-voting-libraries-ui-kit';
import { MockPipe } from 'ng-mocks';
import { ContentElementContainerComponent } from './content-element-container.component';

describe('ContentElementContainerComponent', () => {
    let component: ContentElementContainerComponent;
    let fixture: ComponentFixture<ContentElementContainerComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [
                ContentElementContainerComponent,
                MockPipe(TranslateTextPipe, text => text?.['DE'] ?? ''),
            ],
        }).compileComponents();

        fixture = TestBed.createComponent(ContentElementContainerComponent);
        component = fixture.componentInstance;
    });

    it('should create the component', () => {
        expect(component).toBeTruthy();
    });

    it('should render the container element', () => {
        fixture.detectChanges();
        const container = fixture.nativeElement.querySelector('div');
        expect(container).toBeTruthy();
        expect(container.classList).toContain('bg-white');
        expect(container.classList).toContain('rounded');
        expect(container.classList).toContain('shadow');
    });

    it('should render the logo with the translated title as text alternative', () => {
        fixture.componentRef.setInput('element', {
            logo: {
                src: 'logo.png',
                title: {
                    DE: 'Kanton Post',
                    FR: 'Poste Canton',
                    IT: 'Posta Cantone',
                    RM: 'Posta Chantun',
                },
            },
            contentElements: [],
        } satisfies ContainerContentElement);
        fixture.detectChanges();

        const logo = fixture.nativeElement.querySelector('img');
        expect(logo.getAttribute('src')).toBe('logo.png');
        expect(logo.getAttribute('alt')).toBe('Kanton Post');
    });

    it('should not render a logo when none is configured', () => {
        fixture.componentRef.setInput('element', {
            contentElements: [],
        } satisfies ContainerContentElement);
        fixture.detectChanges();

        expect(fixture.nativeElement.querySelector('img')).toBeFalsy();
    });
});
