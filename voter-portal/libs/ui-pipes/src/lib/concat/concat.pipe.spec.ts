/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import { ConcatPipe } from './concat.pipe';

describe('ConcatPipe', () => {
	let pipe: ConcatPipe;

	beforeEach(() => {
		pipe = new ConcatPipe();
	});

	it('should create an instance', () => {
		expect(pipe).toBeTruthy();
	});

	it('should concatenate two arrays', () => {
		const firstArray = [1, 2, 3];
		const secondArray = [4, 5, 6];
		const result = pipe.transform(firstArray, secondArray);
		expect(result).toEqual([1, 2, 3, 4, 5, 6]);
	});

	it('should return the first array if the second array is undefined', () => {
		const firstArray = [1, 2, 3];
		const result = pipe.transform(firstArray, undefined);
		expect(result).toEqual([1, 2, 3]);
	});

	it('should return the second array if the first array is undefined', () => {
		const secondArray = [4, 5, 6];
		const result = pipe.transform(undefined, secondArray);
		expect(result).toEqual([4, 5, 6]);
	});

	it('should return an  empty array if the both arrays are undefined', () => {
		const result = pipe.transform(undefined, undefined);
		expect(result).toEqual([]);
	});

	it('should handle empty first array', () => {
		const firstArray: number[] = [];
		const secondArray = [4, 5, 6];
		const result = pipe.transform(firstArray, secondArray);
		expect(result).toEqual([4, 5, 6]);
	});

	it('should handle empty second array', () => {
		const firstArray = [1, 2, 3];
		const secondArray: number[] = [];
		const result = pipe.transform(firstArray, secondArray);
		expect(result).toEqual([1, 2, 3]);
	});

	it('should handle both arrays empty', () => {
		const firstArray: number[] = [];
		const secondArray: number[] = [];
		const result = pipe.transform(firstArray, secondArray);
		expect(result).toEqual([]);
	});

	it('should concatenate arrays with different types', () => {
		const firstArray = [1, 2, 3];
		const secondArray = ['a', 'b', 'c'];
		const result = pipe.transform(firstArray, secondArray);
		expect(result).toEqual([1, 2, 3, 'a', 'b', 'c']);
	});
});
