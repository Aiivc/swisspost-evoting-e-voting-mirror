/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {EventElement} from '@vp/landing-page-utils-types';
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {EventElementComponent} from './event-element.component';

describe('EventElementComponent', () => {
	let component: EventElementComponent;
	let fixture: ComponentFixture<EventElementComponent>;

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			imports: [
				EventElementComponent
			]
		}).compileComponents();

		fixture = TestBed.createComponent(EventElementComponent);
		component = fixture.componentInstance;
	});

	it('should create the component when eventElement is provided', () => {
		component.eventElement = { event: {} } as EventElement;
		fixture.detectChanges();
		expect(component).toBeTruthy();
	});

	it('should throw if eventElement input is missing', () => {
		expect(() => fixture.detectChanges()).toThrow();
	});
});