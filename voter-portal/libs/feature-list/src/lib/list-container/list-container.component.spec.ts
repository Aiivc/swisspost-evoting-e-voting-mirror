/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {ListContainerComponent} from './list-container.component';
import {Component} from "@angular/core";

@Component({
	selector: 'vp-host-component',
	template: `
		<vp-list-container>
			<div id="firstColumn">List Content 1</div>
			<div id="secondColumn" secondColumn>List Content 2</div>
		</vp-list-container>
	`,
	standalone: false
})
class TestHostComponent {
}

describe('ListContainerComponent', () => {
	let component: TestHostComponent;
	let fixture: ComponentFixture<TestHostComponent>;

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			declarations: [ListContainerComponent, TestHostComponent],
		}).compileComponents();

		fixture = TestBed.createComponent(TestHostComponent);
		component = fixture.componentInstance;
		fixture.detectChanges();
	});

	it('should render content in the first column', () => {
		const firstColumn = fixture.nativeElement.querySelector('#firstColumn') as HTMLElement;

		expect(firstColumn).toBeTruthy();
		expect(firstColumn.textContent?.trim()).toBe('List Content 1');
	});

	it('should render content in the second column', () => {
		const secondColumn = fixture.nativeElement.querySelector('#secondColumn') as HTMLElement;

		expect(secondColumn).toBeTruthy();
		expect(secondColumn.textContent?.trim()).toBe('List Content 2');
	});
});
