/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
import { Pipe, PipeTransform, SecurityContext } from '@angular/core';
import { DomSanitizer } from '@angular/platform-browser';
import { marked, Renderer } from 'marked';

@Pipe({
  name: 'markdown',
})
export class MarkdownPipe implements PipeTransform {
  constructor(
    private readonly sanitizer: DomSanitizer,
  ) {
  }

  transform(value: string | undefined, denyList?: string[]): string {
    if (!value || !window) {
      return '';
    }

    if (denyList?.length) {
      marked.setOptions({ renderer: new RestrictedRenderer(denyList) });
    }

    return this.sanitizer.sanitize(SecurityContext.HTML, marked.parse(value)) ?? '';
  }
}

class RestrictedRenderer extends Renderer {
  constructor(denyList: string[]) {
    super();

    denyList.forEach((deniedToken) => {
      Object.assign(this, { [deniedToken]: (text: string) => super.text(text) });
    });
  }
}
