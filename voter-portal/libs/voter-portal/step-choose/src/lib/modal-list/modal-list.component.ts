/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { CommonModule } from '@angular/common';
import {
    ChangeDetectionStrategy,
    Component,
    computed,
    effect,
    ElementRef,
    inject,
    OnInit,
    signal,
    viewChild,
} from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { ClearableInputComponent, SelectionModalComponent } from '@vp/voter-portal-ui-components';
import { ConfigurationService } from '@vp/voter-portal-ui-services';
import { normalizeForSearch } from '@vp/voter-portal-util-helpers';
import { EmptyListPosition } from '@vp/voter-portal-util-types';
import {
    ElectionInformation,
    EmptyList,
    List,
    SortByPipe,
    TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';
import { debounceTime } from 'rxjs';
import { ModalListSelectorComponent } from '../modal-list-selector/modal-list-selector.component';

@Component({
    selector: 'vp-modal-list',
    templateUrl: './modal-list.component.html',
    providers: [TranslateTextPipe],
    changeDetection: ChangeDetectionStrategy.Eager,
    imports: [
        FormsModule,
        IconComponent,
        CommonModule,
        SelectionModalComponent,
        ModalListSelectorComponent,
        ClearableInputComponent,
        TranslatePipe,
        SortByPipe,
    ],
})
export class ModalListComponent implements OnInit {
    readonly activeModal = inject(NgbActiveModal);
    private readonly translateTextPipe: TranslateTextPipe = inject(TranslateTextPipe);
    private readonly configurationService: ConfigurationService = inject(ConfigurationService);

    private readonly scrollboxRef = viewChild<ElementRef<HTMLElement>>('scrollbox');

    // modal inputs
    readonly currentList?: List | EmptyList;
    readonly electionInformation!: ElectionInformation;

    newList?: List | EmptyList;
    showUnions = false;

    readonly searchTerm = signal('');
    readonly showUpArrow = signal(false);
    readonly showDownArrow = signal(false);

    readonly filteredLists = computed(() => {
        const lists = this.electionInformation.lists;
        const normalizedSearchTerm = normalizeForSearch(this.searchTerm());

        if (!normalizedSearchTerm) return lists;

        return lists.filter(list => {
            const listName = this.translateTextPipe.transform(list.displayListLine1);
            return normalizeForSearch(listName).includes(normalizedSearchTerm);
        });
    });

    readonly searchResults = toSignal(
        toObservable(
            computed(() => ({
                total: this.electionInformation.lists.length,
                found: this.filteredLists().length,
                term: this.searchTerm(),
            })),
        ).pipe(debounceTime(1000)),
        { initialValue: { total: 0, found: 0, term: '' } },
    );

    get emptyListPosition(): EmptyListPosition {
        return this.configurationService.emptyListPosition ?? EmptyListPosition.End;
    }

    constructor() {
        effect(() => {
            const scrollCont = this.scrollboxRef()?.nativeElement;
            if (!scrollCont) return;
            setTimeout(() => {
                this.showDownArrow.set(scrollCont.scrollHeight > scrollCont.clientHeight);
            });
        });
    }

    ngOnInit(): void {
        this.newList = this.currentList;
    }

    setArrowIconsVisibility(event: Event) {
        const target = event.target as HTMLElement;
        const { scrollTop: scrollPos, scrollHeight, clientHeight: containerHeight } = target;
        const distanceToEdge = 50;

        this.showUpArrow.set(scrollPos >= distanceToEdge);
        this.showDownArrow.set(scrollPos < scrollHeight - containerHeight - distanceToEdge);
    }

    closeModal(): void {
        if (this.newList === this.currentList) {
            this.activeModal.dismiss();
        } else {
            this.activeModal.close(this.newList);
        }
    }
}
