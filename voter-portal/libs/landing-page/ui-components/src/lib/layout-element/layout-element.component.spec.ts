/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {LayoutElementComponent} from './layout-element.component';
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {isContentElement, isEventElement, LayoutElement} from '@vp/landing-page-utils-types';

describe('LayoutElementComponent', () => {
	let component: LayoutElementComponent;
	let fixture: ComponentFixture<LayoutElementComponent>;

	const mockContentElement: LayoutElement = {
		container: {}
	} as any;

	const mockEventElement: LayoutElement = {
		event: {}
	} as any;

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			imports: [
				LayoutElementComponent
			]
		}).compileComponents();

		fixture = TestBed.createComponent(LayoutElementComponent);
		component = fixture.componentInstance;
	});

	it('creates the component with a content element', () => {
		component.layoutElement = mockContentElement;
		fixture.detectChanges();
		expect(component).toBeTruthy();
		expect(isContentElement(component.layoutElement)).toBe(true);
		expect(isEventElement(component.layoutElement)).toBe(false);
	});

	it('creates the component with an event element', () => {
		component.layoutElement = mockEventElement;
		fixture.detectChanges();
		expect(component).toBeTruthy();
		expect(isEventElement(component.layoutElement)).toBe(true);
		expect(isContentElement(component.layoutElement)).toBe(false);
	});

	it('throws an error if layoutElement input is missing', () => {
		// @ts-expect-error
		component.layoutElement = undefined;
		expect(() => fixture.detectChanges()).toThrow();
	});

	it('discards an unknown element type gracefully', () => {
		component.layoutElement = {type: 'unknown', id: 'x'} as any;
		fixture.detectChanges();
		expect(isContentElement(component.layoutElement)).toBe(false);
		expect(isEventElement(component.layoutElement)).toBe(false);
	});
});