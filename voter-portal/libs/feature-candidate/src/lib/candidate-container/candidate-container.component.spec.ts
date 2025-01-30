/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {CandidateContainerComponent} from './candidate-container.component';
import {Component} from "@angular/core";

@Component({
	selector: 'vp-host-component',
	template: `
		<vp-candidate-container [isPositionEmpty]="isPositionEmpty">
			<div id="firstColumn">Candidate Content 1</div>
			<div id="secondColumn" secondColumn>Candidate Content 2</div>
		</vp-candidate-container>
	`,
	standalone: false
})
class TestHostComponent {
	isPositionEmpty?: boolean;
}

describe('CandidateContainerComponent', () => {
	let component: TestHostComponent;
	let fixture: ComponentFixture<TestHostComponent>;

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			declarations: [CandidateContainerComponent, TestHostComponent],
		}).compileComponents();

		fixture = TestBed.createComponent(TestHostComponent);
		component = fixture.componentInstance;
		fixture.detectChanges();
	});

	it('should apply correct base classes', () => {
		const cardComponent = fixture.nativeElement.querySelector('vp-candidate-container') as HTMLElement;

		expect(cardComponent.classList).toContain('candidate--container');
		expect(cardComponent.classList).toContain('card');
		expect(cardComponent.classList).toContain('card-body');
		expect(cardComponent.classList).toContain('mb-2');
	});

	it('should apply correct class when isPositionEmpty is undefined', () => {
		component.isPositionEmpty = undefined;

		fixture.detectChanges();

		const cardComponent = fixture.nativeElement.querySelector('vp-candidate-container') as HTMLElement;
		expect(cardComponent.classList).toContain('border');
		expect(cardComponent.classList).not.toContain('border-dashed');
		expect(cardComponent.classList).not.toContain('text-bg-light');
	});

	it('should apply correct class when isPositionEmpty is true', () => {
		component.isPositionEmpty = true;

		fixture.detectChanges();

		const cardComponent = fixture.nativeElement.querySelector('vp-candidate-container') as HTMLElement;
		expect(cardComponent.classList).toContain('border-dashed');
		expect(cardComponent.classList).not.toContain('text-bg-light');
	});

	it('should apply correct class when isPositionEmpty is false', () => {
		component.isPositionEmpty = false;

		fixture.detectChanges();

		const cardComponent = fixture.nativeElement.querySelector('vp-candidate-container') as HTMLElement;
		expect(cardComponent.classList).toContain('text-bg-light');
		expect(cardComponent.classList).not.toContain('border-dashed');
	});

	it('should render content in the first column', () => {
		const firstColumn = fixture.nativeElement.querySelector('#firstColumn') as HTMLElement;

		expect(firstColumn).toBeTruthy();
		expect(firstColumn.textContent?.trim()).toBe('Candidate Content 1');
	});

	it('should render content in the second column', () => {
		const secondColumn = fixture.nativeElement.querySelector('#secondColumn') as HTMLElement;

		expect(secondColumn).toBeTruthy();
		expect(secondColumn.textContent?.trim()).toBe('Candidate Content 2');
	});
});
