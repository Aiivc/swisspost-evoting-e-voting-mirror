/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormControl } from '@angular/forms';
import { provideMockStore } from '@ngrx/store/testing';
import {
	MockElectionInformation,
	MockTranslateServiceProvider,
	RandomItem,
} from '@vp/shared-util-testing';
import { FAQService } from '@vp/voter-portal-feature-faq';
import { MockProvider } from 'ng-mocks';
import { ChooseElectionCandidateWriteInComponent } from './choose-election-candidate-write-in.component';

describe('ChooseElectionCandidateWriteInComponent', () => {
	let component: ChooseElectionCandidateWriteInComponent;
	let fixture: ComponentFixture<ChooseElectionCandidateWriteInComponent>;

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			imports: [ChooseElectionCandidateWriteInComponent],
			providers: [
				provideMockStore({}),
				MockProvider(FAQService),
				MockTranslateServiceProvider({}),
			],
		}).compileComponents();
	});

	beforeEach(() => {
		fixture = TestBed.createComponent(ChooseElectionCandidateWriteInComponent);
		component = fixture.componentInstance;
		const electionInformation = MockElectionInformation({
			writeInsAllowed: true,
		});
		fixture.componentRef.setInput('electionInformation', electionInformation);
		fixture.componentRef.setInput(
			'emptyPosition',
			RandomItem(electionInformation.emptyList.emptyPositions),
		);
		fixture.componentRef.setInput('writeInControl', new FormControl());
		fixture.componentRef.setInput('writeInsChosenInPrimaryElection', undefined);
		fixture.detectChanges();
	});

	it('should create', () => {
		expect(component).toBeTruthy();
	});
});
