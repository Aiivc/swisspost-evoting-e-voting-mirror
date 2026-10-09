/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ChangeDetectionStrategy, Component } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import {
    ACCORDION_STATE,
    DynamicHeadingComponent,
    HEADING_LEVEL,
    provideHeadingLevel,
} from '@vp/shared-ui-components';
import { MockPresentationGroups, MockVoteTexts, mockTranslateText } from '@vp/shared-util-testing';
import { PresentationGroup, TranslateTextPipe } from 'e-voting-libraries-ui-kit';
import { MockComponent, MockPipe } from 'ng-mocks';
import { ABSTENTION_INFO } from './abstention-info.token';
import { PresentationGroupComponent } from './presentation-group.component';

const multiContentGroup = (): PresentationGroup =>
    MockPresentationGroups({
        abstentionAllowed: true,
        hasElections: false,
        votesTexts: [MockVoteTexts(), MockVoteTexts()],
    });

const singleVoteGroup = (): PresentationGroup =>
    MockPresentationGroups({
        abstentionAllowed: true,
        hasElections: false,
        votesTexts: [MockVoteTexts()],
    });

@Component({
    template: `
        <vp-presentation-group [group]="group" [collapsed]="collapsed" [disabled]="disabled">
            <span data-test="content">projected</span>
            <span abstentionInfo data-test="abstention-info">abstention info</span>
        </vp-presentation-group>
    `,
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
})
class TestingHost {
    group: PresentationGroup = multiContentGroup();
    collapsed = false;
    disabled = false;
}

describe('PresentationGroupComponent', () => {
    let fixture: ComponentFixture<TestingHost>;
    let host: TestingHost;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            declarations: [
                TestingHost,
                PresentationGroupComponent,
                MockComponent(DynamicHeadingComponent),
                MockPipe(TranslateTextPipe, mockTranslateText),
            ],
            providers: [provideHeadingLevel(3)],
        }).compileComponents();

        fixture = TestBed.createComponent(TestingHost);
        host = fixture.componentInstance;
        fixture.detectChanges();
    });

    it('should create', () => {
        expect(host).toBeTruthy();
    });

    describe('hasTitle', () => {
        it('should be true when abstention is allowed and group has multiple content items', () => {
            host.group = multiContentGroup();
            fixture.detectChanges();

            const component = fixture.debugElement.query(By.directive(PresentationGroupComponent))
                .componentInstance as PresentationGroupComponent;
            expect(component.hasTitle()).toBe(true);
        });

        it('should be false when group has a single content item', () => {
            host.group = singleVoteGroup();
            fixture.detectChanges();

            const component = fixture.debugElement.query(By.directive(PresentationGroupComponent))
                .componentInstance as PresentationGroupComponent;
            expect(component.hasTitle()).toBe(false);
        });

        it('should be false when abstention is not allowed', () => {
            host.group = MockPresentationGroups({
                abstentionAllowed: false,
                hasElections: false,
                votesTexts: [MockVoteTexts(), MockVoteTexts()],
            });
            fixture.detectChanges();

            const component = fixture.debugElement.query(By.directive(PresentationGroupComponent))
                .componentInstance as PresentationGroupComponent;
            expect(component.hasTitle()).toBe(false);
        });
    });

    describe('template', () => {
        it('should render group title when hasTitle is true', () => {
            host.group = multiContentGroup();
            fixture.detectChanges();

            expect(fixture.debugElement.query(By.css('.presentation-group-title'))).toBeTruthy();
        });

        it('should not render title section when hasTitle is false', () => {
            host.group = singleVoteGroup();
            fixture.detectChanges();

            expect(fixture.debugElement.query(By.css('.presentation-group-title'))).toBeNull();
        });

        it('should always project content', () => {
            expect(fixture.debugElement.query(By.css('[data-test="content"]'))).toBeTruthy();
        });
    });

    describe('providers', () => {
        it('should increment heading level when hasTitle is true', () => {
            host.group = multiContentGroup();
            fixture.detectChanges();

            const componentDe = fixture.debugElement.query(
                By.directive(PresentationGroupComponent),
            );
            expect(componentDe.injector.get(HEADING_LEVEL)).toBe(4);
        });

        it('should keep heading level unchanged when hasTitle is false', () => {
            host.group = singleVoteGroup();
            fixture.detectChanges();

            const componentDe = fixture.debugElement.query(
                By.directive(PresentationGroupComponent),
            );
            expect(componentDe.injector.get(HEADING_LEVEL)).toBe(3);
        });

        it('should provide abstention info template when hasTitle is false', () => {
            host.group = singleVoteGroup();
            fixture.detectChanges();

            const componentDe = fixture.debugElement.query(
                By.directive(PresentationGroupComponent),
            );
            expect(componentDe.injector.get(ABSTENTION_INFO)).toBeTruthy();
        });

        it('should provide undefined abstention info when hasTitle is true', () => {
            host.group = multiContentGroup();
            fixture.detectChanges();

            const componentDe = fixture.debugElement.query(
                By.directive(PresentationGroupComponent),
            );
            expect(componentDe.injector.get(ABSTENTION_INFO)).toBeUndefined();
        });

        it('should expose collapsed and disabled signals via accordion state', () => {
            host.group = singleVoteGroup();
            host.collapsed = true;
            host.disabled = true;
            fixture.detectChanges();

            const componentDe = fixture.debugElement.query(
                By.directive(PresentationGroupComponent),
            );
            const accordionState = componentDe.injector.get(ACCORDION_STATE);
            expect(accordionState.collapsed()).toBe(true);
            expect(accordionState.disabled()).toBe(true);
        });
    });
});
