import {FormsModule} from '@angular/forms';
import {Component, ElementRef, EventEmitter, Input, Output, ViewChild} from '@angular/core';
import {CommonModule} from '@angular/common';
import {BallotBox} from '@sdm/shared-util-types';
import {TranslateModule} from '@ngx-translate/core';
import {BallotBoxListItemComponent} from '../ballot-box-list-item/ballot-box-list-item.component';

@Component({
	selector: 'sdm-ballot-box-list',
	standalone: true,
	imports: [
		CommonModule,
		FormsModule,
		TranslateModule,
		BallotBoxListItemComponent,
	],
	templateUrl: './ballot-box-list.component.html',
})
export class BallotBoxListComponent {
	@ViewChild('mainCheckbox') mainCheckbox!: ElementRef<HTMLInputElement>;
	@Input({required: true}) ballotBoxes!: Set<BallotBox>;
	@Input({required: true}) describedById!: string;
	@Output() ballotBoxesSelected: EventEmitter<BallotBox[]> = new EventEmitter();
	selectableBallotBoxes: Set<BallotBox> = new Set();
	selectedBallotBoxes: Set<BallotBox> = new Set();

	get allSelected(): boolean {
		return this.selectedBallotBoxes.size === this.selectableBallotBoxes.size;
	}

	get someSelected(): boolean {
		return this.selectedBallotBoxes.size !== 0;
	}

	toggleFromSelectableList(ballotBox: BallotBox, isSelectable: boolean) {
		setTimeout(() => {
			if (isSelectable) {
				this.selectableBallotBoxes.add(ballotBox);
			} else {
				this.selectableBallotBoxes.delete(ballotBox);
			}
		});
	}

	selectOrUnselectAll(shouldSelectAll: boolean) {
		if (shouldSelectAll) {
			this.selectedBallotBoxes = new Set(this.selectableBallotBoxes);
		} else {
			this.selectedBallotBoxes.clear();
		}
		this.ballotBoxesSelected.emit(Array.from(this.selectedBallotBoxes.values()));
	}

	selectOrUnselect(ballotBox: BallotBox, shouldSelectAll: boolean) {
		if (shouldSelectAll) {
			this.selectedBallotBoxes.add(ballotBox);
		} else {
			this.selectedBallotBoxes.delete(ballotBox);
		}

		console.log("selectOrUnselect", Array.from(this.selectedBallotBoxes.values()));
		this.ballotBoxesSelected.emit(Array.from(this.selectedBallotBoxes.values()));


		this.mainCheckbox.nativeElement.indeterminate = this.someSelected && !this.allSelected;
	}
}
