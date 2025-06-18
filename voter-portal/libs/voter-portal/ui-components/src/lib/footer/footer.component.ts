/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import { Component, inject, input } from '@angular/core';
import { ProcessCancellationService } from '@vp/ui-services';

@Component({
	selector: 'vp-footer',
	standalone: false,
	templateUrl: './footer.component.html',
})
export class FooterComponentComponent {
	hasCancelButton = input(false);
	private readonly cancelProcessService = inject(ProcessCancellationService);

	confirmCancel(): void {
		this.cancelProcessService.leaveProcess();
	}
}
