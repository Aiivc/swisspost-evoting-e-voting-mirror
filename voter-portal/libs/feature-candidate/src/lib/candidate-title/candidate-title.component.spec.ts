/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {CandidateTitleComponent} from './candidate-title.component';
import {Component} from "@angular/core";
import {MockPipe} from "ng-mocks";
import {TranslatePipe} from "@ngx-translate/core";
import {RandomInt, RandomString} from "@vp/util-testing";

@Component({
	selector: 'vp-host-component',
	template: `
		<vp-candidate-title [headingLevel]="headingLevel" [position]="position" [numberOfMandates]="numberOfMandates">
			@if (content) {
				{{ content }}
			}
		</vp-candidate-title>
	`,
	standalone: false
})
class TestHostComponent {
	headingLevel = RandomInt(6, 1);
	numberOfMandates = RandomInt();
	position = RandomInt(this.numberOfMandates);
	content?: string;
}

describe('CandidateTitleComponent', () => {
	let component: TestHostComponent;
	let fixture: ComponentFixture<TestHostComponent>;

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			declarations: [
				CandidateTitleComponent,
				TestHostComponent,
				MockPipe(TranslatePipe, (value, args) => [value, ...Object.values(args)].join(' '))
			],
		}).compileComponents();

		fixture = TestBed.createComponent(TestHostComponent);
		component = fixture.componentInstance;
		fixture.detectChanges();
	});

	it('should set the correct aria-level attribute based on the headingLevel input', () => {
		const paragraphElement: HTMLElement = fixture.nativeElement.querySelector('.candidate--title');
		expect(paragraphElement.getAttribute('aria-level')).toBe(component.headingLevel.toString());
	});

	it('should have correct class attributes on the paragraph element', () => {
		const paragraphElement: HTMLElement = fixture.nativeElement.querySelector('.candidate--title');
		expect(paragraphElement.classList).toContain('candidate--title');
		expect(paragraphElement.classList).toContain('h5');
	});

	it('should render ng-content when there is content inside', () => {
		component.content = RandomString();
		fixture.detectChanges();

		const textElements = fixture.nativeElement.querySelectorAll('.candidate--title > :not(.visually-hidden)') as NodeListOf<HTMLElement>;
		expect(textElements.length).toBe(1);
		expect(textElements.item(0).textContent).toContain(component.content);
	});

	it('should display fallback text if no content is provided', () => {
		const textElements = fixture.nativeElement.querySelectorAll('.candidate--title > :not(.visually-hidden)') as NodeListOf<HTMLElement>;
		expect(textElements.length).toBe(2);
		expect(textElements.item(0).textContent).toBe('');
		expect(textElements.item(1).textContent).toContain('listandcandidates.selection');
		expect(textElements.item(1).textContent).toContain(component.position.toString());
	});

	it('should provide information about the position for screen readers', () => {
		const visuallyHiddenText = fixture.nativeElement.querySelector('.candidate--title > .visually-hidden') as HTMLElement;
		expect(visuallyHiddenText.textContent).toContain('listandcandidates.candidatepositionof');
		expect(visuallyHiddenText.textContent).toContain(component.position.toString());
	});
});
