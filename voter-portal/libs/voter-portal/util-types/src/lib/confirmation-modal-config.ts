/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import { NgbModalOptions } from '@ng-bootstrap/ng-bootstrap';

export interface ConfirmationModalConfig {
	content: string | string[];
	title?: string;
	confirmLabel?: string;
	cancelLabel?: string;
	modalOptions?: NgbModalOptions;
}
