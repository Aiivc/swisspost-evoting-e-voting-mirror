/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {Injectable} from '@angular/core';
import {BallotBox, BoardMember} from '@sdm/shared-util-types';
import {map, Observable, tap, timer} from 'rxjs';
import {HttpClient} from "@angular/common/http";

@Injectable({
	providedIn: 'root',
})
export class AuthoriseDecryptService {
	url = '/sdm-tally/validate-electoral-board';

	constructor(private httpClient: HttpClient) {
	}

	getElectoralBoardMembers(): Observable<BoardMember[]> {
		return this.httpClient.get<BoardMember[]>(this.url);
	}

	validatePassword(
		boardMember: BoardMember,
		password: string,
	): Observable<boolean> {
		return this.httpClient.put<boolean>(`${this.url}/${boardMember.id}`, [...password]);
	}
}
