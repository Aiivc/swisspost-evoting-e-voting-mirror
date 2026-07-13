/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
	Component,
	computed,
	inject,
	input,
	TemplateRef,
	viewChild,
} from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe } from '@ngx-translate/core';
import {
	Election,
	PresentationGroup,
	TranslatableText,
	TranslateTextPipe,
	VoteTexts,
} from 'e-voting-libraries-ui-kit';

@Component({
	selector: 'vp-abstention-switch',
	host: { class: 'form-check form-switch form-check-reverse fs-small mb-0' },
	imports: [ReactiveFormsModule, TranslatePipe, TranslateTextPipe],
	templateUrl: './abstention-switch.component.html',
})
export class AbstentionSwitchComponent {
	private readonly modalService = inject(NgbModal);
	private readonly modal = viewChild('modal', { read: TemplateRef });

	readonly control = input.required<FormControl<boolean>>();
	readonly context = input.required<PresentationGroup | Election | VoteTexts>();

	identification = computed(() => {
		const context = this.context();

		if ('voteIdentification' in context) {
			return context.voteIdentification;
		} else if ('electionIdentification' in context) {
			return context.electionIdentification;
		} else {
			return context.presentationGroupIdentification;
		}
	});

	votationsOrElections = computed(() => {
		const context = this.context();

		if ('voteDescription' in context) {
			return [context.voteDescription];
		} else if ('electionDescription' in context) {
			return [context.electionDescription];
		} else {
			const sortedTexts = [
				...context.votesTexts,
				...context.electionsTexts,
			].sort((a, b) => {
				const positionA =
					'votePosition' in a ? a.votePosition : a.electionGroupPosition;
				const positionB =
					'votePosition' in b ? b.votePosition : b.electionGroupPosition;

				return positionA - positionB;
			});

			return sortedTexts.flatMap((text): TranslatableText[] => {
				if ('electionsInformation' in text) {
					return [...text.electionsInformation]
						.map((info) => info.election)
						.sort((a, b) => a.electionPosition - b.electionPosition)
						.map((election) => election.electionDescription);
				}
				return [text.voteDescription];
			});
		}
	});

	confirmAbstention(event: Event) {
		const target = event.target as HTMLInputElement;

		if (!target.checked) return;

		event.preventDefault();

		const modalRef = this.modalService.open(this.modal(), {
			size: 'lg',
		});

		modalRef.result
			.then(() => {
				this.control().setValue(true);
			})
			.catch(() => {
				/* do nothing when modal is dismissed */
			});
	}
}
