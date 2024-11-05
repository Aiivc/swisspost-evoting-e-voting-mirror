import {Component, Inject} from '@angular/core';
import { CommonModule } from '@angular/common';
import {TranslateModule} from "@ngx-translate/core";
import {PageActionsComponent} from "@sdm/shared-ui-components";
import {APP_NAME} from "@sdm/shared-util-types";

@Component({
  selector: 'sdm-goodbye',
  standalone: true,
	imports: [CommonModule, TranslateModule, PageActionsComponent],
  templateUrl: './goodbye.component.html',
})
export class GoodbyeComponent {
	constructor(
		@Inject(APP_NAME) public readonly appName: string,
	) {
	}
}
