/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {inject} from "@angular/core";
import {HttpClient} from "@angular/common/http";
import {ImageService} from "./image.service";
import {ExternalHeaderConfiguration} from "e-voting-libraries-ui-kit";
import {FooterElement, LanguageConfiguration, LayoutElement, PageConfiguration, PhaseEventElement} from "@vp/landing-page-utils-types";
import {BehaviorSubject, combineLatest, map, Observable, ReplaySubject} from "rxjs";

export abstract class ConfigurationService {
	private readonly http = inject(HttpClient);
	private readonly imageService: ImageService = inject(ImageService);
	private readonly faviconSubject = new BehaviorSubject<string>("");
	private readonly pageConfigurationSubject = new ReplaySubject<PageConfiguration>(1);
	private readonly phasesSubject = new ReplaySubject<PhaseEventElement[]>(1);

	protected abstract getConfigurationPath(): string;

	protected readonly pageConfigurationFilename: string = 'layout.json';
	protected readonly phasesFilename: string = 'phases.json';
	protected readonly faviconFilename: string = 'favicon.ico';
	protected readonly logoFilename: string = 'logo.png';

	constructor() {
		const configurationPath = this.getConfigurationPath();

		const configuration$ = this.http.get<PageConfiguration>(`${configurationPath}/${this.pageConfigurationFilename}`);
		const phases$ = this.http.get<PhaseEventElement[]>(`${configurationPath}/${this.phasesFilename}`);
		const logoBase64$ = this.imageService.loadBase64(`${configurationPath}/${this.logoFilename}`);
		const faviconBase64$ = this.imageService.loadBase64(`${configurationPath}/${this.faviconFilename}`);

		combineLatest([configuration$, phases$, logoBase64$, faviconBase64$]).subscribe(
			([configuration, phases, logoBase64, faviconBase64]) => {
				const headerConfig = configuration.headerConfiguration as ExternalHeaderConfiguration;
				headerConfig.logo.src = logoBase64;
				this.pageConfigurationSubject.next(configuration);
				this.phasesSubject.next(phases);
				this.faviconSubject.next(faviconBase64);
			}
		);
	}

	getLayoutConfiguration(): Observable<LayoutElement[]> {
		return this.pageConfigurationSubject.asObservable().pipe(
			map(pageConfiguration => pageConfiguration.layoutConfiguration)
		);
	}

	getHeaderConfiguration(): Observable<ExternalHeaderConfiguration> {
		return this.pageConfigurationSubject.asObservable().pipe(
			map(pageConfiguration => pageConfiguration.headerConfiguration as ExternalHeaderConfiguration)
		);
	}

	getFooterConfiguration(): Observable<FooterElement[]> {
		return this.pageConfigurationSubject.asObservable().pipe(
			map(pageConfiguration => pageConfiguration.footerConfiguration as FooterElement[])
		);
	}

	getLanguageConfiguration(): Observable<LanguageConfiguration> {
		return this.pageConfigurationSubject.asObservable().pipe(
			map(pageConfiguration => pageConfiguration.languageConfiguration as LanguageConfiguration)
		);
	}

	getFavicon(): Observable<string> {
		return this.faviconSubject.asObservable();
	}

	getPhases(): Observable<PhaseEventElement[]> {
		return this.phasesSubject.asObservable();
	}

}
