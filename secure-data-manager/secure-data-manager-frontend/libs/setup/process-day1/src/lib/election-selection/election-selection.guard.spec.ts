/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */

import {ActivatedRouteSnapshot, RouterStateSnapshot, UrlTree,} from '@angular/router';
import {inject, signal} from '@angular/core';
import {Store} from '@ngrx/store';
import {canActivateElectionSelection} from './election-selection.guard';

jest.mock('@angular/core', () => ({
	...jest.requireActual('@angular/core'),
	inject: jest.fn(),
}));

describe('canActivateElectionSelection', () => {
	function getCanActivateResult() {
		return canActivateElectionSelection(
			{} as ActivatedRouteSnapshot,
			{} as RouterStateSnapshot,
		);
	}

	it('should return true if there is a dummy string', () => {
		(inject as jest.Mock).mockReturnValueOnce({
			selectSignal: () => signal([{} as string]),
		});
		expect(getCanActivateResult()).toBe(true);
	});

	it('should return a URL tree to "/upload-configuration" if there is no dummy string', () => {
		const mockUrlTree = {} as UrlTree;
		const mockCreateUrlTree = jest.fn().mockReturnValue(mockUrlTree);

		(inject as jest.Mock).mockImplementation((provider) => {
			return provider === Store
				? {selectSignal: () => signal(null)}
				: {createUrlTree: mockCreateUrlTree};
		});

		expect(getCanActivateResult()).toBe(mockUrlTree);
		expect(mockCreateUrlTree).toHaveBeenNthCalledWith(1, ['day-1/upload-configuration']);
	});
});
