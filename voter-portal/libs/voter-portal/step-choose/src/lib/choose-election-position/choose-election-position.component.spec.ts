/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component, signal } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import {
    MockCandidate,
    MockElectionInformation,
    MockTranslateServiceProvider,
} from '@vp/shared-util-testing';
import { Candidate, ElectionInformation } from 'e-voting-libraries-ui-kit';
import { ChooseElectionCandidateComponent } from '../choose-election-candidate/choose-election-candidate.component';
import { WriteInSelectorComponent } from '../write-in-selector/write-in-selector.component';
import {
    ChooseElectionPositionComponent,
    DeletionEvent,
} from './choose-election-position.component';

function flushMicrotasks(): Promise<void> {
    return new Promise(resolve => setTimeout(resolve, 0));
}

function createAnimation(finished: Promise<unknown>, animationName?: string): Animation {
    return { finished, animationName } as unknown as Animation;
}

function createElement(animations: Animation[] = []): HTMLElement {
    const element = document.createElement('div');
    element.getAnimations = jest.fn().mockReturnValue(animations);

    return element;
}

/** jsdom does not implement `getAnimations`, so the exit animation has to be stubbed. */
function stubAnimations(element: HTMLElement, animations: Animation[] = []): jest.Mock {
    const getAnimations = jest.fn().mockReturnValue(animations);
    element.getAnimations = getAnimations;

    return getAnimations;
}

describe('DeletionEvent', () => {
    it('should fade the element out and make it inert until the animation finished', async () => {
        let finishAnimation!: () => void;
        const element = createElement([
            createAnimation(new Promise<void>(resolve => (finishAnimation = resolve))),
        ]);
        const deletion = new DeletionEvent(element);

        let completed = false;
        const animation = deletion.animate().then(() => (completed = true));

        expect(element.classList.contains('candidate-exit-animated')).toBe(true);
        expect(element.hasAttribute('inert')).toBe(true);

        await flushMicrotasks();
        expect(completed).toBe(false);

        finishAnimation();
        await animation;

        expect(element.classList.contains('candidate-exit-animated')).toBe(false);
        expect(element.hasAttribute('inert')).toBe(false);
    });

    it('should start the animation before the first await, within the same task', () => {
        const element = createElement();
        const deletion = new DeletionEvent(element);

        void deletion.animate();

        expect(element.classList.contains('candidate-exit-animated')).toBe(true);
    });

    it('should restore the element even when an animation is rejected', async () => {
        const element = createElement([
            createAnimation(Promise.reject(new Error('cancelled'))),
            createAnimation(Promise.resolve()),
        ]);
        const deletion = new DeletionEvent(element);

        await expect(deletion.animate()).resolves.toBeUndefined();

        expect(element.classList.contains('candidate-exit-animated')).toBe(false);
        expect(element.hasAttribute('inert')).toBe(false);
    });

    it('should not wait for a still running entry animation', async () => {
        const element = createElement([
            createAnimation(new Promise<void>(() => undefined), 'candidate-entry-animation'),
            createAnimation(Promise.resolve(), 'candidate-exit-animation'),
        ]);
        const deletion = new DeletionEvent(element);

        await deletion.animate();

        expect(element.classList.contains('candidate-exit-animated')).toBe(false);
    });

    it('should only animate once', async () => {
        const element = createElement();
        const deletion = new DeletionEvent(element);

        await deletion.animate();
        await deletion.animate();

        expect(element.getAnimations).toHaveBeenCalledTimes(1);
        expect(element.classList.contains('candidate-exit-animated')).toBe(false);
        expect(element.hasAttribute('inert')).toBe(false);
    });
});

@Component({
    selector: 'vp-test-host',
    imports: [
        ChooseElectionPositionComponent,
        ChooseElectionCandidateComponent,
        WriteInSelectorComponent,
    ],
    template: `
        <vp-choose-election-position
            [animatedEntry]="animatedEntry()"
            (deleted)="deletions.push($event)"
        >
            @if (showCandidate()) {
                <vp-choose-election-candidate
                    [candidate]="candidate"
                    [chosenCandidates]="[candidate]"
                    [filledPositionCount]="1"
                    [electionInformation]="electionInformation"
                />
            } @else {
                <vp-write-in-selector [writeIn]="'Jane Doe'" [isModificationAllowed]="false" />
            }
        </vp-choose-election-position>
    `,
})
class TestHostComponent {
    readonly animatedEntry = signal(false);
    readonly showCandidate = signal(true);

    readonly deletions: DeletionEvent[] = [];

    readonly candidate: Candidate = MockCandidate();
    readonly electionInformation: ElectionInformation = MockElectionInformation();
}

describe('ChooseElectionPositionComponent', () => {
    let fixture: ComponentFixture<TestHostComponent>;
    let host: TestHostComponent;
    let position: HTMLElement;
    let positionComponent: ChooseElectionPositionComponent;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [TestHostComponent],
            providers: [MockTranslateServiceProvider({})],
        }).compileComponents();

        fixture = TestBed.createComponent(TestHostComponent);
        host = fixture.componentInstance;
        fixture.detectChanges();

        const debugPosition = fixture.debugElement.query(
            By.directive(ChooseElectionPositionComponent),
        );

        position = debugPosition.nativeElement;
        positionComponent = debugPosition.componentInstance;
    });

    it('should project its content', () => {
        expect(
            fixture.debugElement.query(By.directive(ChooseElectionCandidateComponent)),
        ).not.toBeNull();
    });

    it('should not animate the entry by default', () => {
        // `animate.enter` is a no-op under jsdom, which has no Web Animations support, so only the
        // bound value can be asserted here.
        expect(positionComponent.entryAnimation()).toBe('');
    });

    it('should animate the entry when requested', () => {
        host.animatedEntry.set(true);
        fixture.detectChanges();

        expect(positionComponent.entryAnimation()).toBe('candidate-entry-animated');
    });

    it('should emit a deletion for its own host element when a candidate is deleted', () => {
        stubAnimations(position);

        fixture.debugElement
            .query(By.directive(ChooseElectionCandidateComponent))
            .query(By.css('.btn-delete'))
            .nativeElement.click();

        expect(host.deletions.length).toBe(1);

        void host.deletions[0].animate();
        expect(position.classList.contains('candidate-exit-animated')).toBe(true);
    });

    it('should emit a deletion when a write-in is deleted', () => {
        host.showCandidate.set(false);
        fixture.detectChanges();

        fixture.debugElement
            .query(By.directive(WriteInSelectorComponent))
            .query(By.css('.btn-delete'))
            .nativeElement.click();

        expect(host.deletions.length).toBe(1);
    });

    it('should not start the exit animation on its own', () => {
        const getAnimations = stubAnimations(position);

        fixture.debugElement
            .query(By.directive(ChooseElectionCandidateComponent))
            .query(By.css('.btn-delete'))
            .nativeElement.click();

        expect(position.classList.contains('candidate-exit-animated')).toBe(false);
        expect(getAnimations).not.toHaveBeenCalled();
    });

    it('should stop proxying a child that is no longer projected', () => {
        host.showCandidate.set(false);
        fixture.detectChanges();

        host.showCandidate.set(true);
        fixture.detectChanges();

        fixture.debugElement
            .query(By.directive(ChooseElectionCandidateComponent))
            .query(By.css('.btn-delete'))
            .nativeElement.click();

        expect(host.deletions.length).toBe(1);
    });
});
