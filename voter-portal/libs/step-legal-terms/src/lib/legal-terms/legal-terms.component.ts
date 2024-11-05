/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {Component, inject, OnDestroy, OnInit} from '@angular/core';
import {ActivatedRoute} from '@angular/router';
import {Store} from '@ngrx/store';
import {TranslateService} from '@ngx-translate/core';
import {ConfigurationService} from '@vp/ui-services';
import {LegalTermsActions} from '@vp/ui-state';
import {AdditionalLegalTerms, BackendConfig, LegalTerms} from '@vp/util-types';
import {map, startWith, Subscription} from 'rxjs';
import {FormBuilder, FormGroup, Validators} from '@angular/forms';

@Component({
	selector: 'vp-legal-terms',
	templateUrl: './legal-terms.component.html',
})
export class LegalTermsComponent implements OnInit, OnDestroy {
	private readonly route = inject(ActivatedRoute);
	private readonly store = inject(Store);
	private readonly configuration = inject(ConfigurationService);
	private readonly translate = inject(TranslateService);
	private readonly fb = inject(FormBuilder);

	electionEventId!: string;
	additionalLegalTerms?: LegalTerms;
	additionalLegalTermsSubscription!: Subscription;
	agreementForm: FormGroup;

	constructor() {
		this.agreementForm = this.fb.group({
			defaultAgreement: [false, Validators.requiredTrue],
		});
	}

	ngOnInit(): void {
		this.electionEventId = this.route.snapshot.paramMap.get(
			'electionEventId'
		) as string;

		this.additionalLegalTermsSubscription = this.translate.onLangChange
			.pipe(
				startWith({lang: this.translate.currentLang}),
				map(({lang}) => {
					const {additionalLegalTerms} = this.configuration;
					return (
						additionalLegalTerms &&
						additionalLegalTerms[lang as keyof AdditionalLegalTerms]
					);
				})
			)
			.subscribe((additionalLegalTerms: LegalTerms | undefined) => {
				// reset all checkboxes to be unchecked
				this.agreementForm.reset();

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
							this.fb.control(false, Validators.requiredTrue)
						);
					}
				}
			});
	}

	ngOnDestroy() {
		this.additionalLegalTermsSubscription.unsubscribe();
	}

	agree(): void {
		const config: BackendConfig = {
			lang: this.translate.currentLang,
			electionEventId: this.electionEventId,
			identification: this.configuration.identification
		};

		this.store.dispatch(LegalTermsActions.agreeClicked({config}));
	}
}
