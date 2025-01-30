/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {QuestionTitleComponent} from './question-title.component';
import {Component} from "@angular/core";
import {MockStandardQuestion, mockTranslateText, RandomInt} from "@vp/util-testing";
import {MockPipe} from "ng-mocks";
import {MarkdownPipe, TranslateTextPipe} from "@vp/ui-pipes";

@Component({
	selector: 'vp-host-component',
	template: `
		<vp-question-title [headingLevel]="headingLevel" [question]="question"/>
	`,
	standalone: false
})
class TestHostComponent {
	headingLevel = RandomInt(6, 1);
	question = MockStandardQuestion();
}

describe('QuestionTitleComponent', () => {
	let component: TestHostComponent;
	let fixture: ComponentFixture<TestHostComponent>;
	let markdownTransformFn: jest.Mock;

	beforeEach(async () => {
		markdownTransformFn = jest.fn((value: string) => `transformed ${value}`);

		await TestBed.configureTestingModule({
			declarations: [
				QuestionTitleComponent,
				TestHostComponent,
				MockPipe(MarkdownPipe, markdownTransformFn),
				MockPipe(TranslateTextPipe, mockTranslateText)
			],
		}).compileComponents();

		fixture = TestBed.createComponent(TestHostComponent);
		component = fixture.componentInstance;
		fixture.detectChanges();
	});

	it('should set the correct aria-level attribute based on the headingLevel input', () => {
		const paragraphElement: HTMLElement = fixture.nativeElement.querySelector('.question--title');
		expect(paragraphElement.getAttribute('aria-level')).toBe(component.headingLevel.toString());
	});

	it('should correctly render the question number', () => {
		const numberElement = fixture.nativeElement.querySelector('.question--number') as HTMLElement;

		expect(numberElement.textContent?.trim()).toBe(
			`${component.question.questionNumber}.`
		);
	});

	it('should correctly render the question label', () => {
		const labelElement = fixture.nativeElement.querySelector('.question--label') as HTMLElement;

		expect(labelElement.textContent?.trim()).toBe(
			markdownTransformFn(component.question.ballotQuestion.question.DE)
		);
	});
});
