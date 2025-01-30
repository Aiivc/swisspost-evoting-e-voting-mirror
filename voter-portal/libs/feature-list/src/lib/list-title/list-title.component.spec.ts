/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {ListTitleComponent} from './list-title.component';
import {Component} from "@angular/core";
import {RandomInt, RandomString} from "@vp/util-testing";
import {MockPipe} from "ng-mocks";
import {TranslatePipe} from "@ngx-translate/core";

@Component({
	selector: 'vp-host-component',
	template: `
		<vp-list-title [headingLevel]="headingLevel">
			@if (content) {
				{{ content }}
			}
		</vp-list-title>
	`,
	standalone: false
})
class TestHostComponent {
	headingLevel = RandomInt(6, 1);
	content?: string;
}

describe('ListTitleComponent', () => {
	let component: TestHostComponent;
	let fixture: ComponentFixture<TestHostComponent>;

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			declarations: [
				ListTitleComponent,
				TestHostComponent,
				MockPipe(TranslatePipe, value => value)
			],
		}).compileComponents();

		fixture = TestBed.createComponent(TestHostComponent);
		component = fixture.componentInstance;
		fixture.detectChanges();
	});

	it('should set the correct aria-level attribute based on the headingLevel input', () => {
		const paragraphElement: HTMLElement = fixture.nativeElement.querySelector('.list--name');
		expect(paragraphElement.getAttribute('aria-level')).toBe(component.headingLevel.toString());
	});

	it('should render ng-content when there is content inside', () => {
		component.content = RandomString();
		fixture.detectChanges();

		const textElements = fixture.nativeElement.querySelectorAll('.list--name > :not(.visually-hidden)') as NodeListOf<HTMLElement>;
		expect(textElements.length).toBe(1);
		expect(textElements.item(0).textContent).toContain(component.content);
	});

	it('should display fallback text if no content is provided', () => {
		const textElements = fixture.nativeElement.querySelectorAll('.list--name > :not(.visually-hidden)') as NodeListOf<HTMLElement>;
		expect(textElements.length).toBe(2);
		expect(textElements.item(0).textContent).toBe('');
		expect(textElements.item(1).textContent).toContain('listandcandidates.list');
	});

	it('should provide information about the position for screen readers', () => {
		const visuallyHiddenText = fixture.nativeElement.querySelector('.list--name > .visually-hidden') as HTMLElement;
		expect(visuallyHiddenText.textContent).toContain('listandcandidates.selectedlist');
	});
});
