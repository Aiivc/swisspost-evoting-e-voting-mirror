/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ExternalHeaderConfiguration } from 'e-voting-libraries-ui-kit';
import { ContentElement } from './content-element';
import { FooterElement } from './footer-element';
import { LanguageConfiguration } from './language-configuration';

export interface PageConfiguration {
    headerConfiguration: ExternalHeaderConfiguration;
    contentConfiguration: ContentElement[];
    footerConfiguration: FooterElement;
    languageConfiguration?: LanguageConfiguration;
}
