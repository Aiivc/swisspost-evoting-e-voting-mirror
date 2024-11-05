/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */

import { CommonModule } from '@angular/common';
import { NgModule } from '@angular/core';
import { MarkdownPipe } from './markdown/markdown.pipe';
import { TranslateTextPipe } from './translate-text/translate-text.pipe';
import { SortByPipe } from './sort-by/sort-by.pipe';
import { ConcatPipe } from './concat/concat.pipe';

@NgModule({
	imports: [CommonModule],
	declarations: [MarkdownPipe, TranslateTextPipe, SortByPipe, ConcatPipe],
	exports: [MarkdownPipe, TranslateTextPipe, SortByPipe, ConcatPipe],
})
export class UiPipesModule {}
