/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {FooterElement} from "./footer-element";
import {LayoutElement} from "./layout-element";
import {HeaderConfiguration} from "./header-configuration";
import {LanguageConfiguration} from "./language-configuration";

export interface PageConfiguration {
	headerConfiguration: HeaderConfiguration;
	layoutConfiguration: LayoutElement[];
	footerConfiguration: FooterElement[];
	languageConfiguration?: LanguageConfiguration;
}