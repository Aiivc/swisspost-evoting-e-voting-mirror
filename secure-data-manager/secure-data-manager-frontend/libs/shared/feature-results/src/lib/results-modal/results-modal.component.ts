/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {Component, DestroyRef, inject, Input, OnInit} from '@angular/core';
import {NgbActiveModal} from '@ng-bootstrap/ng-bootstrap';
import {ResultsService} from "../results.service";
import {BallotBoxResults} from "@sdm/shared-util-types";
import {takeUntilDestroyed} from "@angular/core/rxjs-interop";
import {isElectionTexts, isVoteTexts} from "@sdm/shared-util-helpers";
import {Observable} from "rxjs";

@Component({
	selector: 'sdm-results-modal',
	templateUrl: './results-modal.component.html',
	standalone: false
})
export class ResultsModalComponent implements OnInit {
	@Input() ballotBoxId!: string;

	ballotBoxResults$!: Observable<BallotBoxResults>;

	protected readonly isVoteTexts = isVoteTexts;
	protected readonly isElectionTexts = isElectionTexts;
	readonly activeModal = inject(NgbActiveModal);
	private readonly resultsService = inject(ResultsService);

	private readonly destroyRef = inject(DestroyRef);

	ngOnInit(): void {
		this.ballotBoxResults$ = this.resultsService.getBallotBoxResults(this.ballotBoxId).pipe(
			takeUntilDestroyed(this.destroyRef)
		);
	}

}
