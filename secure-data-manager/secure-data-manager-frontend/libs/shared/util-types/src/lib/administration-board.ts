/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {BoardMember} from './board-member';

export interface AdministrationBoard {
  id: string;
  defaultTitle: string;
  defaultDescription: string;
  alias: string;
  minimumThreshold: string;
  status: string;
  boardMembers: BoardMember[];
  details: string;
  synchronized: string;
}
