/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import { TranslatableText } from 'e-voting-libraries-ui-kit';
import { OptionalCandidateSortMode } from './candidate-sort-mode';
import { ExtendedAuthenticationFactorType } from './extended-authentication-factor-type';
import { HeaderConfig } from './header-config';

export interface VoterPortalConfig {
    electionEventId: string;
    extendedAuthenticationFactorType: ExtendedAuthenticationFactorType;
    contestsCapabilities: ContestsCapabilities;
    requestTimeout: RequestTimeout;
    header?: HeaderConfig;
    translatePlaceholders?: TranslatePlaceholders;
    explanationSection?: ExplanationSection;
    additionalFAQs?: AdditionalFAQs;
    favicon?: string;
    eGovTokenRedirectUrl?: string;
    maxExtendedFactorAttempts?: number;
    emptyListPosition?: EmptyListPosition;
    optionalCandidateSortModes?: OptionalCandidateSortMode[];
    landingPageRedirectUrl?: string;
}

export enum EmptyListPosition {
    Start = 'START',
    End = 'END',
}

// Contests capabilities
export interface ContestsCapabilities {
    writeIns: boolean;
}

// Request timeout
export interface RequestTimeout {
    authenticateVoter: number;
    sendVote: number;
    confirmVote: number;
}

// Translate placeholders
export type TranslatePlaceholders = Record<string, TranslatableText>;

// Additional legal terms
export interface ExplanationSection {
    mainTitle: TranslatableText;
    sectionTitle: TranslatableText;
    terms: TranslatableText[];
    buttonText: TranslatableText;
    buttonLink: TranslatableText;
    confirm: TranslatableText;
}

// Additional FAQs
export interface FAQSectionContent {
    faqTitle: TranslatableText;
    content: TranslatableText[];
}

export type AdditionalFAQs = FAQSectionContent[];
