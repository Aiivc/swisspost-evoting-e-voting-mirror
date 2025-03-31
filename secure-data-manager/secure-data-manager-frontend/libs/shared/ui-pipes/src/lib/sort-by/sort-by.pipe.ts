/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {Pipe, PipeTransform} from '@angular/core';

/**
 * Compares a property of objects contained in an array and sorts the array accordingly in ascending order.
 *
 * @usage
 * This pipe is pure; therefore, it will execute only if you replace the input array, not if you mutate it.
 */
@Pipe({
	name: 'sortBy',
	standalone: false
})
export class SortByPipe implements PipeTransform {
	// simple key (path = 'key')
	transform<T extends object, K1 extends keyof T>(array: T[], path: K1): T[]
	// nested keys (path = 'objectKey.nestedObjectKey')
	transform<T extends object, K1 extends keyof T>(array: T[], path: K1 extends string ? `${K1}.${string}` : never): T[]
	// mixed objects (path = 'firstObjectKey/secondObjectKey')
	transform<T1 extends object, T2 extends object>(array: (T1 | T2)[], path: `${string}/${string}`): (T1 | T2)[]
	transform<T extends object>(array: T[], path: string): T[] {
		return [...array].sort((a, b) => {
			const valueA = this.getValue(a, path);
			const valueB = this.getValue(b, path);

			if (typeof valueA === 'number') {
				return typeof valueB === 'number' ? valueA - valueB : -1;
			}

			if (typeof valueA === 'string') {
				return typeof valueB === 'string' ? valueA.localeCompare(valueB) : -1;
			}

			return 1;
		});
	}

	private getValue(obj: object, path: string): unknown {
		// for mixed objects (path = 'firstObjectKey/secondObjectKey') get value for each path individually until you find one that is defined
		const paths = path.split('/');
		if (paths.length > 2) return;

		if (paths.length > 1) {
			const [firstPath, secondPath] = paths;
			return this.getValue(obj, firstPath) ?? this.getValue(obj, secondPath);
		}

		// for nested keys (path = 'objectKey.nestedObjectKey') traverse the object key after key
		const keys = path.split('.');
		return keys.reduce((value: unknown, key: string) => {
			const valueIsObject = value && typeof value === 'object';
			return valueIsObject && key in value ? value[key as keyof typeof value] : undefined;
		}, obj);
	}
}
