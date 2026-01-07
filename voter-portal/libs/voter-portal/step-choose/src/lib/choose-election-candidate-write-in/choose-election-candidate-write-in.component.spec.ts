/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {FormControl, FormsModule} from '@angular/forms';
import {provideMockStore} from '@ngrx/store/testing';
import {TranslateModule} from '@ngx-translate/core';
import {FAQService} from '@vp/voter-portal-feature-faq';
import {MockProvider} from 'ng-mocks';
import {MockElectionInformation, MockTranslateServiceProvider, RandomItem} from '@vp/shared-util-testing';
import {ChooseElectionCandidateWriteInComponent} from './choose-election-candidate-write-in.component';

describe('ChooseElectionCandidateWriteInComponent', () => {
	let component: ChooseElectionCandidateWriteInComponent;
	let fixture: ComponentFixture<ChooseElectionCandidateWriteInComponent>;

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			declarations: [ChooseElectionCandidateWriteInComponent],
			providers: [
				provideMockStore({}),
				MockProvider(FAQService),
				MockTranslateServiceProvider({})
			],
			imports: [FormsModule, TranslateModule],
		}).compileComponents();
	});

	beforeEach(() => {
		fixture = TestBed.createComponent(ChooseElectionCandidateWriteInComponent);
		component = fixture.componentInstance;
		component.electionInformation = MockElectionInformation({
			writeInsAllowed: true,
		});
		component.emptyPosition = RandomItem(
			component.electionInformation.emptyList.emptyPositions,
		);
		component.writeInControl = new FormControl();
		fixture.detectChanges();
	});

	it('should create', () => {
		expect(component).toBeTruthy();
	});
});
