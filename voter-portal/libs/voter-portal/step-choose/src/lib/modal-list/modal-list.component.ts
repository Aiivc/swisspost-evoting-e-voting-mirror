/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
	Component,
	DestroyRef,
	effect,
	ElementRef,
	inject,
	OnInit,
	signal,
	viewChild,
} from '@angular/core';
import {
	FormControl,
	FormGroup,
	FormsModule,
	ReactiveFormsModule,
} from '@angular/forms';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import {
	Candidate,
	EmptyList,
	List,
	SortByPipe,
	TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { IconComponent } from '@vp/shared-ui-components';
import { ModalListSelectorComponent } from '../modal-list-selector/modal-list-selector.component';
import { TranslatePipe } from '@ngx-translate/core';
import { ClearableInputComponent } from '@vp/voter-portal-ui-components';
import { CommonModule } from '@angular/common';
import { EmptyListPosition } from '@vp/voter-portal-util-types';
import { ConfigurationService } from '@vp/voter-portal-ui-services';

@Component({
	selector: 'vp-modal-list',
	templateUrl: './modal-list.component.html',
	providers: [TranslateTextPipe],
	imports: [
		ReactiveFormsModule,
		FormsModule,
		IconComponent,
		CommonModule,
		ModalListSelectorComponent,
		ClearableInputComponent,
		TranslatePipe,
		SortByPipe,
	],
})
export class ModalListComponent implements OnInit {
	lists!: List[];
	candidates!: Candidate[];
	chosenList!: List | EmptyList | undefined;
	emptyList!: EmptyList;
	emptyListPosition?: EmptyListPosition;
	readonly activeModal = inject(NgbActiveModal);
	readonly filter = new FormGroup({
		displayListLine1: new FormControl<string>('', { nonNullable: true }),
	});

	private readonly scrollboxRef =
		viewChild<ElementRef<HTMLElement>>('scrollbox');

	filteredLists!: List[];

	showDetails = false;
	readonly showUpArrow = signal(false);
	readonly showDownArrow = signal(false);

	private readonly destroyRef: DestroyRef = inject(DestroyRef);
	private readonly translateTextPipe: TranslateTextPipe =
		inject(TranslateTextPipe);
	private readonly configurationService: ConfigurationService =
		inject(ConfigurationService);

	constructor() {
		effect(() => {
			const scrollCont = this.scrollboxRef()?.nativeElement;
			if (!scrollCont) return;
			setTimeout(() => {
				this.showDownArrow.set(
					scrollCont.scrollHeight > scrollCont.clientHeight,
				);
			});
		});
	}

	get displayListLine1() {
		return this.filter.controls.displayListLine1;
	}

	get effectiveEmptyListPosition(): EmptyListPosition {
		return this.configurationService.emptyListPosition ?? EmptyListPosition.End;
	}

	get searchResultsProperties(): object {
		return {
			resultCount: this.filteredLists.length,
			listCount: this.lists.length,
			searchTerm: this.displayListLine1.value,
		};
	}

	ngOnInit() {
		this.filterLists();
		this.filter.valueChanges
			.pipe(takeUntilDestroyed(this.destroyRef))
			.subscribe(() => {
				this.filterLists();
			});
	}

	private filterLists() {
		const { displayListLine1 } = this.filter.getRawValue();

		this.filteredLists = this.lists.filter(
			(list) =>
				!displayListLine1 ||
				this.translateTextPipe
					.transform(list.displayListLine1)
					.toLowerCase()
					.includes(displayListLine1.toLowerCase()),
		);
	}

	changeSelection(list: List | EmptyList) {
		this.chosenList = list;
	}

	setArrowIconsVisibility(event: Event) {
		const target = event.target as HTMLElement;
		const {
			scrollTop: scrollPos,
			scrollHeight,
			clientHeight: containerHeight,
		} = target;
		const distanceToEdge = 50;

		this.showUpArrow.set(scrollPos >= distanceToEdge);
		this.showDownArrow.set(
			scrollPos < scrollHeight - containerHeight - distanceToEdge,
		);
	}
}
