/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */

import {CommonModule} from '@angular/common';
import {Component, ElementRef, forwardRef, Input, ViewChild,} from '@angular/core';
import {ControlValueAccessor, FormsModule, NG_VALUE_ACCESSOR,} from '@angular/forms';
import {TranslateModule} from '@ngx-translate/core';
import {ToastService} from '@sdm/shared-ui-services';

type OnChangeFn = (files: File[]) => void;
type OnTouchedFn = () => void;

@Component({
	selector: 'sdm-dropzone',
	standalone: true,
	imports: [CommonModule, FormsModule, TranslateModule],
	templateUrl: './dropzone.component.html',
	providers: [
		{
			provide: NG_VALUE_ACCESSOR,
			useExisting: forwardRef(() => DropzoneComponent),
			multi: true,
		},
	],
})
export class DropzoneComponent implements ControlValueAccessor {
	@ViewChild('fileInput') fileInput!: ElementRef<HTMLInputElement>;
	@Input() maxCount?: number;
	@Input() acceptedExtensions?: string[];
	files: File[] = [];
	hasFileDraggedOver = false;
	isTouched = false;

	private onChange?: OnChangeFn;
	private onTouched?: OnTouchedFn;

	constructor(private readonly toastService: ToastService) {
	}

	writeValue(files: unknown): void {
		if (Array.isArray(files) && files.every((item) => item instanceof File)) {
			this.files = files;
		}
	}

	registerOnChange(onChange: OnChangeFn): void {
		this.onChange = onChange;
	}

	registerOnTouched(onTouched: OnTouchedFn): void {
		this.onTouched = onTouched;
	}

	registerDroppedFile(e: DragEvent) {
		this.hasFileDraggedOver = false;

		const files = e.dataTransfer?.files;
		if (files) {
			this.addFiles(files);
			if (!this.isTouched) this.markControlAsTouched();
		}
	}

	registerFilesFromInput(e: Event) {
		const {files} = e.target as HTMLInputElement;
		if (files) this.addFiles(files);
	}

	removeFileAt(index: number) {
		this.files.splice(index, 1);
		if (this.onChange) this.onChange(this.files);
	}

	markControlAsTouched() {
		this.isTouched = true;
		if (this.onTouched) this.onTouched();
	}

	cancelDefault(e: DragEvent) {
		e.stopPropagation();
		e.preventDefault();
	}

	private addFiles(fileList: FileList) {
		const files = Array.from(fileList);

		if (!this.isCountValid(files)) {
			this.toastService.error([
				'components.dropzone.maxExceeded',
				{maxLength: this.maxCount},
			]);
			return;
		}

		if (!this.areExtensionsValid(files)) {
			this.toastService.error([
				'components.dropzone.incorrectTypes',
				{extensions: this.acceptedExtensions?.join(', ')},
			]);
			return;
		}

		this.files = this.files.concat(files);
		if (this.onChange) this.onChange(this.files);
	}

	private isCountValid(files: File[]): boolean {
		if (!this.maxCount) return true;

		return this.files.length + files.length <= this.maxCount;
	}

	private areExtensionsValid(files: File[]): boolean {
		if (!this.acceptedExtensions) return true;

		return files.every((file) => {
			const fileExtension = file.name.replace(/^.*(?=\.)/, '');
			return this.acceptedExtensions?.includes(fileExtension);
		});
	}
}
