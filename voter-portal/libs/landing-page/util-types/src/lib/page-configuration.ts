/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {LayoutElement} from "./layout-element";
import {HeaderConfiguration} from "./header-configuration";
import {FooterElement} from "@vp/shared-util-types";

export interface PageConfiguration {
	headerConfiguration: HeaderConfiguration;
	layoutConfiguration: LayoutElement[];
	footerConfiguration: FooterElement[];
}