/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {InitializationPageComponent} from './initialization-page.component';
import {RouterTestingModule} from "@angular/router/testing";
import {provideMockStore} from "@ngrx/store/testing";

describe('InitializationPageComponent', () => {
	let component: InitializationPageComponent;
	let fixture: ComponentFixture<InitializationPageComponent>;

	beforeEach(() => {
		TestBed.configureTestingModule({
			imports: [RouterTestingModule],
			providers: [provideMockStore({initialState: {}}),]
		});
		fixture = TestBed.createComponent(InitializationPageComponent);
		component = fixture.componentInstance;
		fixture.detectChanges();
	});

	it('should create', () => {
		expect(component).toBeTruthy();
	});
});
