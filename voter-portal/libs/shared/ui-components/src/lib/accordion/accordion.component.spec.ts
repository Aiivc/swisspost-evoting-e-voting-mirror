/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ChangeDetectionStrategy, Component, signal } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { NgbAccordionModule } from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe } from '@ngx-translate/core';
import { RandomInt, RandomString } from '@vp/shared-util-testing';
import { MockPipe } from 'ng-mocks';
import { provideHeadingLevel } from '../heading-level.token';
import { ACCORDION_STATE } from './accordion-state.token';
import { AccordionComponent } from './accordion.component';

@Component({
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    template: `
        <vp-accordion
            [headingLevel]="headingLevel"
            [collapsed]="collapsed"
            [disabled]="disabled"
            [containerClass]="containerClass"
            [bodyClass]="bodyClass"
        >
            <ng-container title>{{ title }}</ng-container>
            <ng-container body>{{ body }}</ng-container>
        </vp-accordion>
    `,
})
class TestingHost {
    headingLevel: number | undefined = RandomInt(6, 1);
    collapsed: boolean | undefined = undefined;
    disabled: boolean | undefined = undefined;
    containerClass = RandomString();
    bodyClass = RandomString();
    title = RandomString();
    body = RandomString();
}

describe('AccordionComponent', () => {
    let component: TestingHost;
    let fixture: ComponentFixture<TestingHost>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            declarations: [TestingHost, AccordionComponent, MockPipe(TranslatePipe)],
            imports: [NgbAccordionModule],
            providers: [provideHeadingLevel(3)],
        }).compileComponents();

        fixture = TestBed.createComponent(TestingHost);
        component = fixture.componentInstance;
        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });

    it('should render an accordion section', () => {
        const section = fixture.debugElement.query(By.css('section.accordion'));
        expect(section).toBeTruthy();
    });

    it('should render the correct header', () => {
        const accordionHeader: HTMLElement = fixture.debugElement.query(
            By.css('.accordion-header'),
        ).nativeElement;
        expect(accordionHeader.localName).toBe(`h${component.headingLevel}`);
    });

    it('should render the title in the accordion button', () => {
        const accordionButton: HTMLElement = fixture.debugElement.query(
            By.css('.accordion-button'),
        ).nativeElement;
        expect(accordionButton.textContent).toContain(component.title);
    });

    it('should render the body content in the accordion body', () => {
        const accordionBody: HTMLElement = fixture.debugElement.query(
            By.css('.accordion-body'),
        ).nativeElement;
        expect(accordionBody.textContent).toContain(component.body);
    });

    it('should apply provided class to the container', () => {
        const accordionItem = fixture.debugElement.query(By.css('.accordion-item'));
        expect(accordionItem.classes[component.containerClass]).toBeTruthy();
    });

    it('should apply provided class to the body', () => {
        const accordionBody = fixture.debugElement.query(By.css('.accordion-body'));
        expect(accordionBody.classes[component.bodyClass]).toBeTruthy();
    });

    function getAccordion(): AccordionComponent {
        return fixture.debugElement.query(By.directive(AccordionComponent))
            .componentInstance as AccordionComponent;
    }

    it('should resolve to not collapsed and not disabled by default', () => {
        expect(getAccordion()['resolvedState']()).toEqual({ collapsed: false, disabled: false });
    });

    it('should reflect the collapsed and disabled inputs', () => {
        component.collapsed = true;
        component.disabled = true;
        fixture.detectChanges();

        expect(getAccordion()['resolvedState']()).toEqual({ collapsed: true, disabled: true });
    });

    it('should disable the accordion button when disabled', () => {
        component.disabled = true;
        fixture.detectChanges();

        const button: HTMLButtonElement = fixture.debugElement.query(
            By.css('.accordion-button'),
        ).nativeElement;
        expect(button.disabled).toBe(true);
    });

    it('should fall back to the injected heading level when the input is unset', () => {
        component.headingLevel = undefined;
        fixture.detectChanges();

        expect(getAccordion()['resolvedHeadingLevel']()).toBe(3);
    });
});

describe('AccordionComponent with injected state', () => {
    let component: TestingHost;
    let fixture: ComponentFixture<TestingHost>;
    const injectedCollapsed = signal(true);
    const injectedDisabled = signal(true);

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            declarations: [TestingHost, AccordionComponent, MockPipe(TranslatePipe)],
            imports: [NgbAccordionModule],
            providers: [
                provideHeadingLevel(3),
                {
                    provide: ACCORDION_STATE,
                    useValue: { collapsed: injectedCollapsed, disabled: injectedDisabled },
                },
            ],
        }).compileComponents();

        fixture = TestBed.createComponent(TestingHost);
        component = fixture.componentInstance;
        fixture.detectChanges();
    });

    function getAccordion(): AccordionComponent {
        return fixture.debugElement.query(By.directive(AccordionComponent))
            .componentInstance as AccordionComponent;
    }

    it('should fall back to the injected state when inputs are unset', () => {
        expect(getAccordion()['resolvedState']()).toEqual({ collapsed: true, disabled: true });
    });

    it('should prefer the inputs over the injected state', () => {
        component.collapsed = false;
        component.disabled = false;
        fixture.detectChanges();

        expect(getAccordion()['resolvedState']()).toEqual({ collapsed: false, disabled: false });
    });
});
