/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ChosenCandidate, ChosenWriteIn } from 'e-voting-libraries-ui-kit';

export type FilledCandidate = ChosenCandidate & { candidateIdentification: string };
export type FilledWriteIn = ChosenWriteIn & { writeIn: string };
export type FilledPosition = FilledCandidate | FilledWriteIn;
