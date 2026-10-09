/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import { ContentElement } from '@vp/landing-page-utils-types';

export interface ModeElement {
    id: string;
    hideLandingPageContent: boolean;
    contentElements: ContentElement[];
}
