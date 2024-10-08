/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {BallotBoxCategory} from "./ballot-box-category";

export interface BallotBox {
	id: string;
	defaultTitle: string;
	category: BallotBoxCategory;
	test: boolean;
	dateFrom: string;
	dateTo: string;
	gracePeriod: number;
}
