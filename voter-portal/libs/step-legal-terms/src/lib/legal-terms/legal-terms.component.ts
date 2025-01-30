/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {Component, DestroyRef, inject, OnInit} from '@angular/core';
import {ActivatedRoute} from '@angular/router';
import {Store} from '@ngrx/store';
import {TranslateService} from '@ngx-translate/core';
import {ConfigurationService} from '@vp/ui-services';
import {getHasAcceptedLegalTerms, LegalTermsActions} from '@vp/ui-state';
import {AdditionalLegalTerms, LegalTerms} from '@vp/util-types';
import {map, startWith} from 'rxjs';
import {FormBuilder, FormGroup, Validators} from '@angular/forms';
import {takeUntilDestroyed} from "@angular/core/rxjs-interop";

@Component({
	selector: 'vp-legal-terms',
	templateUrl: './legal-terms.component.html',
	standalone: false
})
export class LegalTermsComponent implements OnInit {
	private readonly route = inject(ActivatedRoute);
	private readonly store = inject(Store);
	private readonly configuration = inject(ConfigurationService);
	private readonly translate = inject(TranslateService);
	private readonly fb = inject(FormBuilder);
	private readonly destroyRef = inject(DestroyRef);

	electionEventId!: string;
	additionalLegalTerms?: LegalTerms;
	agreementForm: FormGroup;

	constructor() {
		this.agreementForm = this.fb.group({
			defaultAgreement: [this.agreed, Validators.requiredTrue],
		});
	}

	ngOnInit(): void {
		this.electionEventId = this.route.snapshot.paramMap.get(
			'electionEventId'
		) as string;

		this.translate.onLangChange
			.pipe(
				map(({lang}) => lang),
				startWith(this.translate.currentLang),
				map((lang) => this.configuration.additionalLegalTerms?.[lang as keyof AdditionalLegalTerms]),
				takeUntilDestroyed(this.destroyRef)
			)
			.subscribe((additionalLegalTerms: LegalTerms | undefined) => {
				// Remove all existing additionalAgreement controls
				Object.keys(this.agreementForm.controls).forEach((controlName) => {
					if (controlName.startsWith('additionalAgreement-')) {
						this.agreementForm.removeControl(controlName);
					}
				});

				this.additionalLegalTerms = additionalLegalTerms;
				if (additionalLegalTerms) {
					for (let i = 0; i < additionalLegalTerms.sections.length; i++) {
						this.agreementForm.addControl(
							`additionalAgreement-${i}`,
							this.fb.control(this.agreed, Validators.requiredTrue)
						);
					}
				}
			});

		this.translate.onLangChange
			.pipe(
				takeUntilDestroyed(this.destroyRef)
			)
			.subscribe(() => {
				// reset all checkboxes to be unchecked
				this.agreementForm.reset();
			});
	}

	get agreed(): boolean {
		return !!this.store.selectSignal(getHasAcceptedLegalTerms)();
	}

	agree(): void {
		this.store.dispatch(LegalTermsActions.agreeClicked());
	}
}
