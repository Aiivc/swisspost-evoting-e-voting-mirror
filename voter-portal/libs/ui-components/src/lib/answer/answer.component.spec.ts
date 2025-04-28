/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {AnswerComponent} from './answer.component';
import {MockProvider} from "ng-mocks";
import {RadioControlValueAccessor} from "@angular/forms";

describe('AnswerComponent', () => {
	let component: AnswerComponent;
	let fixture: ComponentFixture<AnswerComponent>;

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			declarations: [AnswerComponent],
			providers: [MockProvider(RadioControlValueAccessor)]
		}).compileComponents();

		fixture = TestBed.createComponent(AnswerComponent);
		component = fixture.componentInstance;
		fixture.detectChanges();
	});

	it('should create', () => {
		expect(component).toBeTruthy();
	});

	it('should trigger a click on the radio button when the component is clicked', () => {
		component.formControl = {click: jest.fn()} as unknown as HTMLInputElement;
		fixture.debugElement.nativeElement.click();
		expect(component.formControl.click).toHaveBeenCalledTimes(1);
	});
});
