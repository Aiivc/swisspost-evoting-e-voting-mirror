/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {LayoutPageComponent} from './layout-page.component';
import {TenantConfigurationService} from '@vp/landing-page-data-access';
import {of, throwError} from 'rxjs';

describe('LayoutPageComponent', () => {
	let component: LayoutPageComponent;
	let fixture: ComponentFixture<LayoutPageComponent>;
	let mockConfigurationService: jest.Mocked<TenantConfigurationService>;

	beforeEach(() => {
		mockConfigurationService = {
			getLayoutConfiguration: jest.fn()
		} as any;

		TestBed.configureTestingModule({
			imports: [LayoutPageComponent],
			providers: [
				{ provide: TenantConfigurationService, useValue: mockConfigurationService }
			]
		});

		fixture = TestBed.createComponent(LayoutPageComponent);
		component = fixture.componentInstance;
	});

	it('should set layoutConfiguration with values from service on init', () => {
		const mockConfig = [{ id: 'el1' }] as any;
		mockConfigurationService.getLayoutConfiguration.mockReturnValue(of(mockConfig));
		component.ngOnInit();
		expect(component.layoutConfiguration).toEqual(mockConfig);
	});

	it('should handle empty configuration from service', () => {
		mockConfigurationService.getLayoutConfiguration.mockReturnValue(of([]));
		component.ngOnInit();
		expect(component.layoutConfiguration).toEqual([]);
	});

	it('should not set layoutConfiguration if service throws error', () => {
		mockConfigurationService.getLayoutConfiguration.mockReturnValue(throwError(() => new Error('fail')));
		component.layoutConfiguration = [{ id: 'existing' }] as any;
		component.ngOnInit();
		expect(component.layoutConfiguration).toEqual([{ id: 'existing' }]);
	});
});