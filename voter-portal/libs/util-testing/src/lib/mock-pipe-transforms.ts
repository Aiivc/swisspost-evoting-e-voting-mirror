/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {TranslatableText} from "@vp/util-types";

export const mockSortBy = (val: any) => val;
export const mockConcat = (val1: any, val2: any) => [...val1 ?? [], ...val2 ?? []];
export const mockTranslateText = (text: TranslatableText) => text.DE;
