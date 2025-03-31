/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */

import { CommonModule } from '@angular/common';
import { NgModule } from '@angular/core';
import { TranslateTextPipe } from './translate-text/translate-text.pipe';
import { SortByPipe } from './sort-by/sort-by.pipe';
import { ConcatPipe } from './concat/concat.pipe';
import {MarkdownPipe} from "./markdown/markdown.pipe";

@NgModule({
	imports: [CommonModule],
	declarations: [TranslateTextPipe, SortByPipe, MarkdownPipe, ConcatPipe],
	exports: [TranslateTextPipe, SortByPipe, MarkdownPipe, ConcatPipe],
})
export class UiPipesModule {}
