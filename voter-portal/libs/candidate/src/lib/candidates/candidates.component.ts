/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
import {Component, Input, OnChanges, SimpleChanges, TemplateRef} from '@angular/core';
import {TranslateService} from '@ngx-translate/core';
import {ElectionContest, ICandidate, ICandidateDetail, IContest, IContestUserData} from '@swiss-post/types';

interface ICandidateTemplateContext {
  candidate: ICandidate | null;
  candidateIndex: number;
}

@Component({
  selector: 'swp-candidates',
  templateUrl: './candidates.component.html',
  styleUrls: ['./candidates.component.scss'],
})
export class CandidatesComponent implements OnChanges {
  @Input() electionContest!: ElectionContest;
  @Input() contestUserData: IContestUserData | undefined;
  @Input() rightColumnTemplate: TemplateRef<ICandidateTemplateContext> | undefined;
  @Input() showCandidateDetails = false;
  candidateSeats!: (ICandidate | null)[];

  @Input() set contest(value: IContest | undefined) {
    if (value) {
      this.electionContest = new ElectionContest(value);
    }
  }

  constructor(
    private readonly translate: TranslateService,
  ) {
  }

  ngOnChanges({contest, electionContest}: SimpleChanges) {
    const newContest: IContest = contest?.currentValue || electionContest?.currentValue;
    if (newContest) {
      this.candidateSeats = Array.from({length: newContest.candidatesQuestion?.maxChoices ?? 0});
    }
  }

  getCandidate(candidateIndex: number): ICandidate | null {
    const candidateId = this.contestUserData?.candidates
      ? this.contestUserData?.candidates[candidateIndex].candidateId
      : null;
    return this.electionContest.getCandidate(candidateId);
  }

  getCandidateDetails(candidate: ICandidate | null): string[] {
    const candidateDetailKeys: (keyof ICandidateDetail)[] = [
      "candidateType_attribute3",
      "candidateType_attribute2",
    ];

    return candidateDetailKeys.reduce((candidateDetails, detailKey) => {
      const detail = candidate && candidate.details[detailKey];
      return detail ? [...candidateDetails, detail] : candidateDetails;
    }, [] as string[]);
  }

  getCandidatePlaceholder(index: number): string {
    if (!this.contestUserData) {
      return this.translate.instant('listandcandidates.selection', {position: index + 1});
    }

    return this.electionContest.blankCandidate?.details?.text ||
      this.translate.instant('listandcandidates.nocandidatechosen');
  }

  getScreenReaderLabel(index: number): string | null {
    const positionDetails = {
      position: index + 1,
      maxChoices: this.electionContest.candidatesQuestion?.maxChoices
    };

    return this.contestUserData
      ? this.translate.instant('listandcandidates.candidatepositionof', positionDetails)
      : null;
  }

  getTemplateContext(index: number): ICandidateTemplateContext {
    return {candidate: this.getCandidate(index), candidateIndex: index};
  }
}
