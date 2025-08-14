/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {By} from '@angular/platform-browser';
import {Subject} from "rxjs";
import {MockPipe} from 'ng-mocks';
import {IconComponent} from '@vp/shared-ui-components';
import {TranslateTextPipe} from 'e-voting-libraries-ui-kit';
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {ContentElementButtonComponent} from './content-element-button.component';
import {LangChangeEvent, TranslateService} from "@ngx-translate/core";

class MockTranslateService {
	currentLang = 'DE';
	onLangChange = new Subject<LangChangeEvent>();
}

describe('ContentElementButtonComponent', () => {
	let component: ContentElementButtonComponent;
	let fixture: ComponentFixture<ContentElementButtonComponent>;
	let translateService: MockTranslateService;

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			imports: [
				ContentElementButtonComponent,
				MockPipe(TranslateTextPipe),
				IconComponent
			],
			providers: [
				{ provide: TranslateService, useClass: MockTranslateService }
			]
		}).compileComponents();

		fixture = TestBed.createComponent(ContentElementButtonComponent);
		component = fixture.componentInstance;
		component.element = {
			text: {DE: 'DE', FR: 'FR', IT: 'IT', RM: 'RM'},
			link: ""
		}
		translateService = TestBed.inject(TranslateService) as any;
	});

	it('should create the component', () => {
		expect(component).toBeTruthy();
	});

	it('renders primary button with default values', () => {
		fixture.detectChanges();
		expect(component.secondary).toBeFalsy();
		expect(component.grid).toBeFalsy();
		const button = fixture.nativeElement.querySelector('a');
		expect(button).toBeTruthy();
		expect(button.classList).toContain('btn-dark');
	});

	it('renders secondary button when secondary input is true', () => {
		component.secondary = true;
		fixture.detectChanges();
		expect(component.secondary).toBeTruthy();
		const button = fixture.nativeElement.querySelector('a');
		expect(button).toBeTruthy();
		expect(button.classList).toContain('btn-outline-dark');
	});

	it('applies fill style when fill input is true', () => {
		component.grid = true;
		fixture.detectChanges();
		expect(component.grid).toBeTruthy();
		const button = fixture.nativeElement.querySelector('a');
		expect(button).toBeTruthy();
		expect(button.classList).toContain('w-100');
	});

	it('renders icon if element.icon is provided', () => {
		component.element = {
			text: {DE: 'DE', FR: 'FR', IT: 'IT', RM: 'RM'},
			link: "",
			icon: 'arrows'
		}
		fixture.detectChanges();
		const icon = fixture.debugElement.query(By.directive(IconComponent));
		expect(icon).toBeTruthy();
		expect(icon.componentInstance.name).toEqual('arrows');
	});

	it('throws error if element input is missing', () => {
		component.element = null as any; // Simulate missing element
		expect(() => fixture.detectChanges()).toThrow();
	});

	it('current language is updated on language change', () => {
		component.element.addLanguageParameter = true;
		fixture.detectChanges();
		expect(component.currentLanguage).toBe('DE');
		translateService.onLangChange.next({lang: 'IT'} as LangChangeEvent);
		expect(component.currentLanguage).toBe('IT');
	});
});