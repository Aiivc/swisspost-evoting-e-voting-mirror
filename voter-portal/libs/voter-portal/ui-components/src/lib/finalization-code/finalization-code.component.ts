/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { AsyncPipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { Store } from '@ngrx/store';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { FAQService } from '@vp/voter-portal-feature-faq';
import { getDefinedVoteCastReturnCode } from '@vp/voter-portal-ui-state';
import { FAQSection } from '@vp/voter-portal-util-types';
import { map } from 'rxjs/operators';
import { AnswerComponent } from '../answer/answer.component';

@Component({
	selector: 'vp-finalization-code',
	templateUrl: './finalization-code.component.html',
	imports: [IconComponent, AnswerComponent, AsyncPipe, TranslatePipe],
})
export class FinalizationCodeComponent {
	private readonly faqService = inject(FAQService);
	private readonly store = inject(Store);
	protected readonly FAQSection = FAQSection;

	voteCastReturnCode$ = this.store.pipe(
		getDefinedVoteCastReturnCode,
		map((voteCastReturnCode) => this.formatVoteCastCode(voteCastReturnCode)),
	);

	showFAQ(section: FAQSection): void {
		this.faqService.showFAQ(section);
	}

	formatVoteCastCode(voteCastReturnCode: string): string | null {
		return new RegExp(/^\d{8}$/).test(voteCastReturnCode)
			? `${voteCastReturnCode.slice(0, 4)} ${voteCastReturnCode.slice(4)}`
			: null;
	}
}
