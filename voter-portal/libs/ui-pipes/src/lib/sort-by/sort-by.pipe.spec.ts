/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {SortByPipe} from './sort-by.pipe';

describe('SortByPipe', () => {
	let pipe: SortByPipe;

	beforeEach(() => {
		pipe = new SortByPipe();
	});

	it('should sort array of objects by numerical property', () => {
		const array = [{id: 3}, {id: 1}, {id: 2}];
		const result = pipe.transform(array, 'id');
		expect(result).toEqual([{id: 1}, {id: 2}, {id: 3}]);
	});

	it('should sort array of objects by string property', () => {
		const array = [{name: 'Charlie'}, {name: 'Alice'}, {name: 'Bob'}];
		const result = pipe.transform(array, 'name');
		expect(result).toEqual([{name: 'Alice'}, {name: 'Bob'}, {name: 'Charlie'}]);
	});

	it('should sort array of objects by nested property', () => {
		const array = [{info: {key: 3}}, {info: {key: 1}}, {info: {key: 2}}];
		const result = pipe.transform(array, 'info.key');
		expect(result).toEqual([{info: {key: 1}}, {info: {key: 2}}, {info: {key: 3}}]);
	});

	it('should handle empty array', () => {
		const array: any[] = [];
		const result = pipe.transform(array, 'value');
		expect(result).toEqual([]);
	});

	it('should handle array with missing properties', () => {
		const array = [{value: 3}, {}, {value: 2}];
		const result = pipe.transform(array, 'value');
		expect(result).toEqual([{value: 2}, {value: 3}, {}]);
	});
});
