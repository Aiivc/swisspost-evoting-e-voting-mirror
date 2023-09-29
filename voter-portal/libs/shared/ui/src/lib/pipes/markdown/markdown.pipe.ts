/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
import { Pipe, PipeTransform, SecurityContext } from '@angular/core';
import { DomSanitizer } from '@angular/platform-browser';
import { marked, Renderer } from 'marked';

interface MarkdownOption {
  allowLinks: boolean;
}

@Pipe({
  name: 'markdown',
})
export class MarkdownPipe implements PipeTransform {
  constructor(
    private readonly sanitizer: DomSanitizer,
  ) {
  }

  transform(value: string | undefined, markdownOption: MarkdownOption = { allowLinks: true }): string {
    if (!value || !window) {
      return '';
    }

    marked.setOptions({ renderer: new RestrictedRenderer(markdownOption) });

    return this.sanitizer.sanitize(SecurityContext.HTML, marked.parseInline(value)) ?? '';
  }
}

class RestrictedRenderer extends Renderer {
  denyList = ['image'];
  constructor(markdownOptions: MarkdownOption) {
    super();

    if (!markdownOptions.allowLinks) this.denyList.push('link');

    this.denyList.forEach((deniedToken) => {
      Object.assign(this, { [deniedToken]: (text: string) => super.text(text) });
    });
  }
}
