/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {MockComponent, MockModule, MockPipe, MockProvider} from 'ng-mocks';
import {signal, Signal} from '@angular/core';
import {ReviewComponent} from './review.component';
import {ReviewVoteComponent} from '../review-vote/review-vote.component';
import {ReviewElectionGroupComponent} from '../review-election-group/review-election-group.component';
import {Store} from '@ngrx/store';
import {By} from '@angular/platform-browser';
import {UiComponentsModule} from '@vp/ui-components';
import {TranslateModule} from '@ngx-translate/core';
import {ConcatPipe, SortByPipe} from '@vp/ui-pipes';
import {mockConcat, mockSortBy} from '@vp/util-testing';
import {ConfirmationService} from '@vp/ui-confirmation';
import {of} from 'rxjs';
import {ProcessCancellationService} from '@vp/ui-services';
import {NgbModal, NgbModalRef} from '@ng-bootstrap/ng-bootstrap';
import {UiDirectivesModule} from '@vp/ui-directives';

describe('ReviewComponent', () => {
	let component: ReviewComponent;
	let fixture: ComponentFixture<ReviewComponent>;
	let confirmationService: ConfirmationService;
	let processCancellationService: ProcessCancellationService;

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			declarations: [
				ReviewComponent,
				MockComponent(ReviewVoteComponent),
				MockComponent(ReviewElectionGroupComponent),
				MockPipe(SortByPipe, mockSortBy),
				MockPipe(ConcatPipe, mockConcat),
			],
			imports: [
				MockModule(TranslateModule),
				MockModule(UiComponentsModule),
				MockModule(UiDirectivesModule),
			],
			providers: [
				MockProvider(Store, {
					selectSignal: <K>() => signal(<K>null) as Signal<K>,
				}),
				MockProvider(ConfirmationService, {confirm: () => of(true)}),
				MockProvider(ProcessCancellationService),
				MockProvider(NgbModal, {
					open: () => ({shown: of(null)}) as unknown as NgbModalRef,
				}),
			],
		}).compileComponents();

		confirmationService = TestBed.inject(ConfirmationService);
		processCancellationService = TestBed.inject(ProcessCancellationService);
		fixture = TestBed.createComponent(ReviewComponent);
		component = fixture.componentInstance;
		fixture.detectChanges();
	});

	it('should create', () => {
		expect(component).toBeTruthy();
	});

	describe('sealing vote', () => {
		it('should call confirmSeal on seal button click', () => {
			jest.spyOn(confirmationService, 'confirm');
			const buttonElement = fixture.debugElement.query(
				By.css('#btn_seal_vote'),
			).nativeElement;
			buttonElement.click();
			fixture.detectChanges();

			expect(confirmationService.confirm).toBeCalled();
		});
	});

	describe('buttons', () => {
		it('should show the sealing confirmation modal when the "Seal" button is clicked', () => {
			jest.spyOn(confirmationService, 'confirm');
			const buttonElement = fixture.debugElement.query(
				By.css('#btn_seal_vote'),
			).nativeElement;
			buttonElement.click();
			fixture.detectChanges();

			expect(confirmationService.confirm).toBeCalled();
		});

		it('should call confirmCancel on cancel-button click', () => {
			jest.spyOn(processCancellationService, 'cancelVote');
			const buttonElement = fixture.debugElement.query(
				By.css('#btn_cancel'),
			).nativeElement;
			buttonElement.click();
			fixture.detectChanges();

			expect(processCancellationService.cancelVote).toBeCalled();
		});
	});
});
