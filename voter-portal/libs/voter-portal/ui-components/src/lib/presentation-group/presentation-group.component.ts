/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { NgTemplateOutlet } from '@angular/common';
import {
	Component,
	computed,
	effect,
	inject,
	input,
	Signal,
	signal,
	WritableSignal,
} from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { NgbCollapse } from '@ng-bootstrap/ng-bootstrap';
import {
	DynamicHeadingComponent,
	HEADING_LEVEL,
} from '@vp/shared-ui-components';
import {
	PresentationGroup,
	PresentationGroupAnswers,
	TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';
import { FormGroupFrom } from 'libs/voter-portal/util-types/src/lib/forms';
import { of, switchMap } from 'rxjs';
import { ABSTENTION_CONTROL } from '../abstention-control.token';
import { AbstentionSwitchComponent } from '../abstention-switch/abstention-switch.component';

@Component({
	selector: 'vp-presentation-group',
	templateUrl: './presentation-group.component.html',
	host: { class: 'presentation-group my-4 my-sm-5' },
	providers: [
		{ provide: HEADING_LEVEL, useFactory: () => signal(1) },
		{
			provide: ABSTENTION_CONTROL,
			useFactory: () => {
				const component = inject(PresentationGroupComponent);
				return component.hasTitle() ? null : component.abstentionControl();
			},
		},
	],
	imports: [
		AbstentionSwitchComponent,
		NgbCollapse,
		DynamicHeadingComponent,
		TranslateTextPipe,
		NgTemplateOutlet,
	],
})
export class PresentationGroupComponent {
	private readonly parentLevel = inject(HEADING_LEVEL, { skipSelf: true });
	private readonly level = inject(HEADING_LEVEL) as WritableSignal<number>;

	readonly group = input.required<PresentationGroup>();
	readonly answers = input<FormGroupFrom<PresentationGroupAnswers>>();

	readonly hasTitle = computed(() => {
		const { votesTexts, electionsTexts } = this.group();

		const groupContent = [
			...votesTexts,
			...electionsTexts.flatMap((election) => election.electionsInformation),
		];

		return groupContent.length > 1;
	});

	readonly abstentionControl = computed(
		() => this.answers()?.controls.abstention,
	);

	readonly hasAbstained: Signal<boolean> = toSignal(
		toObservable(this.abstentionControl).pipe(
			switchMap((control) => (control ? control.valueChanges : of(false))),
		),
		{ initialValue: false },
	);

	isContentHidden = false;

	constructor() {
		effect(() => {
			this.level.set(this.parentLevel() + (this.hasTitle() ? 1 : 0));
		});
	}
}
