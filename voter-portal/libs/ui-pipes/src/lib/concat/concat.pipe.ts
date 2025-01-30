/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {Pipe, PipeTransform} from '@angular/core';

@Pipe({
	name: 'concat',
	standalone: false
})
export class ConcatPipe implements PipeTransform {
	transform<T1, T2>(firstArray: T1[] | undefined, secondArray: T2[] | undefined): (T1 | T2)[] {
		if (firstArray && secondArray) return [...firstArray, ...secondArray];
		if (firstArray) return firstArray;
		if (secondArray) return secondArray;
		return [];
	}
}
