/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
import {Component, Input, OnInit} from '@angular/core';
import {NgbActiveModal} from '@ng-bootstrap/ng-bootstrap';
import {ICandidate, ICandidateList} from '@swiss-post/types';

@Component({
  selector: 'swp-list-selector',
  templateUrl: './list-selector.component.html',
  styleUrls: ['./list-selector.component.scss'],
})
export class ListSelectorComponent implements OnInit {
  @Input() list!: ICandidateList;
  candidates: ICandidate[] = [];
  areDetailsCollapsed = true;

  constructor(
    private readonly activeModal: NgbActiveModal,
  ) {
  }

  ngOnInit() {
    this.list.candidates.forEach((candidate) => {
      const positions = candidate.details.candidateType_positionOnList?.split(',') ?? [];
      positions.forEach((position) => {
        this.candidates[parseInt(position) - 1] = candidate;
      })
    });
  }

  selectList() {
    this.activeModal.close(this.list);
  }
}
