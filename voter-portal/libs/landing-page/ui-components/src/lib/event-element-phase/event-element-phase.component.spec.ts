/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {of, Subject} from 'rxjs';
import {ActivatedRoute} from '@angular/router';
import {PhaseEventElement} from '@vp/landing-page-utils-types';
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {EventElementPhaseComponent} from './event-element-phase.component';
import {TenantConfigurationService} from '@vp/landing-page-data-access';

describe('EventElementPhaseComponent', () => {
	let component: EventElementPhaseComponent;
	let fixture: ComponentFixture<EventElementPhaseComponent>;

	const mockDefaultPhase1 = {id: 'phase1', level: 1, active: true, state: {DE: '', FR: '', IT: '', RM: ''}} as PhaseEventElement;
	const mockOtherPhase1 = {id: 'phase1', level: 2, active: false, state: {DE: '', FR: '', IT: '', RM: ''}} as PhaseEventElement;
	const mockOtherPhase2 = {id: 'phase2', level: 1, active: false, state: {DE: '', FR: '', IT: '', RM: ''}} as PhaseEventElement;
	const mockDefaultPhase2 = {id: 'phase2', level: 2, active: true, state: {DE: '', FR: '', IT: '', RM: ''}} as PhaseEventElement;
	const mockPhases: PhaseEventElement[] = [mockDefaultPhase1, mockOtherPhase1, mockOtherPhase2, mockDefaultPhase2];
	const mockQueryParams$ = new Subject<any>();
	const mockActivatedRoute = {
		queryParamMap: mockQueryParams$.asObservable()
	};

	const mockTenantConfigurationService = {
		getPhases: jest.fn(() => of(mockPhases))
	};

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			imports: [EventElementPhaseComponent],
			providers: [
				{provide: TenantConfigurationService, useValue: mockTenantConfigurationService},
				{provide: ActivatedRoute, useValue: mockActivatedRoute}
			]
		}).compileComponents();

		fixture = TestBed.createComponent(EventElementPhaseComponent);
		component = fixture.componentInstance;
	});

	it('should filter phases for both phase1 and phase2', () => {
		fixture.detectChanges();
		const queryParamMap = {
			get: (key: string) => key === 'phases' ? 'phase1,2|phase2,1' : null
		};

		// PhaseId = 'phase1'
		component.phaseId = 'phase1';
		mockQueryParams$.next(queryParamMap);

		expect(component['filteredPhases']).toEqual([mockOtherPhase1]);

		// PhaseId = 'phase2'
		component.phaseId = 'phase2';
		mockQueryParams$.next(queryParamMap);

		expect(component['filteredPhases']).toEqual([mockOtherPhase2]);
	});

	it('should filter phases only for phase1 if no phase2 is specified', () => {
		fixture.detectChanges();
		const queryParamMap = {
			get: (key: string) => key === 'phases' ? 'phase1,2' : null
		};

		// PhaseId = 'phase1'
		component.phaseId = 'phase1';
		mockQueryParams$.next(queryParamMap);

		expect(component['filteredPhases']).toEqual([mockOtherPhase1]);

		// PhaseId = 'phase2'
		component.phaseId = 'phase2';
		mockQueryParams$.next(queryParamMap);

		expect(component['filteredPhases']).toEqual([mockDefaultPhase2]);
	});

	it('should filter phases only for phase2 if no phase1 is specified', () => {
		fixture.detectChanges();
		const queryParamMap = {
			get: (key: string) => key === 'phases' ? 'phase2,1' : null
		};

		// PhaseId = 'phase1'
		component.phaseId = 'phase1';
		mockQueryParams$.next(queryParamMap);

		expect(component['filteredPhases']).toEqual([mockDefaultPhase1]);

		// PhaseId = 'phase2'
		component.phaseId = 'phase2';
		mockQueryParams$.next(queryParamMap);

		expect(component['filteredPhases']).toEqual([mockOtherPhase2]);
	});

	it.each([
		{
			description: 'invalid query param',
			queryParamMap: { get: (key: string) => key === 'phases' ? 'invalid_format' : null }
		},
		{
			description: 'no query param present',
			queryParamMap: { get: () => null }
		}
	])('should fallback to default filtering if $description', ({ queryParamMap }) => {
		fixture.detectChanges();

		component.phaseId = 'phase1';
		mockQueryParams$.next(queryParamMap);
		expect(component['filteredPhases']).toEqual([mockDefaultPhase1]);

		component.phaseId = 'phase2';
		mockQueryParams$.next(queryParamMap);
		expect(component['filteredPhases']).toEqual([mockDefaultPhase2]);
	});
});