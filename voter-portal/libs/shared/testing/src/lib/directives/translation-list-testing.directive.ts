/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
import { Directive, Input, TemplateRef, ViewContainerRef } from '@angular/core';

@Directive({
  selector: '[translationList]',
})
export class TranslationListTestingDirective {
  constructor(
    private readonly templateRef: TemplateRef<{ key: string }>,
    private readonly viewContainer: ViewContainerRef,
  ) {
  }

  @Input() set translationList(key: string | undefined) {
    if (key) {
      this.viewContainer.createEmbeddedView(this.templateRef, { key });
    }
  }
}
