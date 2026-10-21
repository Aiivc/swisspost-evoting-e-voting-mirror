/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FooterElement } from '@vp/landing-page-utils-types';
import { MockComponent } from 'ng-mocks';
import { ContentElementHeadingComponent } from '../content-element-heading/content-element-heading.component';
import { ContentElementLinkComponent } from '../content-element-link/content-element-link.component';
import { ContentElementParagraphComponent } from '../content-element-paragraph/content-element-paragraph.component';
import { FooterElementComponent } from './footer-element.component';

describe('FooterElementComponent', () => {
    let component: FooterElementComponent;
    let fixture: ComponentFixture<FooterElementComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [
                FooterElementComponent,
                MockComponent(ContentElementLinkComponent),
                MockComponent(ContentElementHeadingComponent),
                MockComponent(ContentElementParagraphComponent),
            ],
        }).compileComponents();

        fixture = TestBed.createComponent(FooterElementComponent);
        component = fixture.componentInstance;
    });

    function setFooterElement(footerElement: FooterElement): void {
        fixture.componentRef.setInput('footerElement', footerElement);
        fixture.detectChanges();
    }

    it('should create the component', () => {
        expect(component).toBeTruthy();
    });

    it('should render the content inside a footer landmark', () => {
        setFooterElement({ footerLinks: [] });

        const footer = fixture.nativeElement.querySelector('footer');
        expect(footer).toBeTruthy();
        expect(footer.classList).toContain('border-top');
    });

    it('should keep the footer styling container', () => {
        setFooterElement({ footerLinks: [] });

        const container = fixture.nativeElement.querySelector('footer > div');
        expect(container.classList).toContain('container-lg');
        expect(container.classList).toContain('footer');
    });

    it('should not render anything without a footer element', () => {
        expect(fixture.nativeElement.querySelector('footer')).toBeFalsy();
    });
});
