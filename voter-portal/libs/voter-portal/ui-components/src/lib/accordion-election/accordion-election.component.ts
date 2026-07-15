/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { NgTemplateOutlet } from '@angular/common';
import {
    Component,
    TemplateRef,
    computed,
    contentChild,
    contentChildren,
    inject,
    input,
} from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { TranslatePipe } from '@ngx-translate/core';
import {
    AccordionComponent,
    DynamicHeadingComponent,
    IconComponent,
} from '@vp/shared-ui-components';
import {
    ElectionInformation,
    EmptyPosition,
    SortByPipe,
    TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';
import { ABSTENTION_CONTROL } from '../abstention-control.token';
import { AbstentionSwitchComponent } from '../abstention-switch/abstention-switch.component';
import { ElectionCandidateGroupDirective } from './election-candidate-group.directive';

@Component({
	selector: 'vp-accordion-election',
	templateUrl: './accordion-election.component.html',
	imports: [
		AccordionComponent,
		DynamicHeadingComponent,
		AbstentionSwitchComponent,
		NgTemplateOutlet,
		ReactiveFormsModule,
		TranslatePipe,
		TranslateTextPipe,
		SortByPipe,
		IconComponent,
	],
})
export class AccordionElectionComponent {
	protected readonly abstentionControl = inject(ABSTENTION_CONTROL, {
		optional: true,
	});

	readonly listTemplate = contentChild<TemplateRef<{}>>('listTemplate');
	readonly candidateHeaderTemplate = contentChild<TemplateRef<{}>>(
		'candidateHeaderTemplate',
	);
	readonly positionTemplate =
		contentChild<TemplateRef<{ emptyPosition: EmptyPosition }>>(
			'positionTemplate',
		);

	readonly candidateGroups = contentChildren(ElectionCandidateGroupDirective);

	readonly electionInformation = input.required<ElectionInformation>();
	readonly filledPositionCount = input<number>();
	readonly showCandidates = input(true);

	readonly numberOfMandates = computed(
		() => this.electionInformation().election.numberOfMandates,
	);
}
