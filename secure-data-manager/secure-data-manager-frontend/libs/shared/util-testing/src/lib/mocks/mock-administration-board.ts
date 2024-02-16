/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {AdministrationBoard} from '@sdm/shared-util-types';
import {RandomArray} from '../randoms/random-array';
import {MockBoardMember} from './mock-board-member';

let administrationBoardIndex = 0;

export class MockAdministrationBoard implements AdministrationBoard {
  id = `electionEvent_${administrationBoardIndex}`;

  defaultTitle = `${this.id}_defaultTitle`;
  alias = `${this.id}_alias`;
  boardMembers = RandomArray(MockBoardMember);
  defaultDescription = `${this.id}_defaultDescription`;
  details = `${this.id}_details`;
  minimumThreshold = `${this.id}_minimumThreshold`;
  status = `${this.id}_status`;
  synchronized = `${this.id}_synchronized`;

  constructor() {
    administrationBoardIndex++;
  }
}
