/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {QuestionContainerComponent} from './question-container.component';
import {Component} from "@angular/core";

@Component({
	selector: 'vp-host-component',
	template: `
		<vp-question-container>
			<div id="firstColumn">Question Content 1</div>
			<div id="secondColumn" secondColumn>Question Content 2</div>
		</vp-question-container>
	`,
	standalone: false
})
class TestHostComponent {
}

describe('QuestionContainerComponent', () => {
	let component: TestHostComponent;
	let fixture: ComponentFixture<TestHostComponent>;

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			declarations: [QuestionContainerComponent, TestHostComponent],
		}).compileComponents();

		fixture = TestBed.createComponent(TestHostComponent);
		component = fixture.componentInstance;
		fixture.detectChanges();
	});

	it('should render content in the first column', () => {
		const firstColumn = fixture.nativeElement.querySelector('#firstColumn') as HTMLElement;

		expect(firstColumn).toBeTruthy();
		expect(firstColumn.textContent?.trim()).toBe('Question Content 1');
	});

	it('should render content in the second column', () => {
		const secondColumn = fixture.nativeElement.querySelector('#secondColumn') as HTMLElement;

		expect(secondColumn).toBeTruthy();
		expect(secondColumn.textContent?.trim()).toBe('Question Content 2');
	});
});
