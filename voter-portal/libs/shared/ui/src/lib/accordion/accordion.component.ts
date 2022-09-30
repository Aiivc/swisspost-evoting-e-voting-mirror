/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
import {Component, Input} from '@angular/core';

@Component({
  selector: 'swp-accordion',
  templateUrl: './accordion.component.html',
  styleUrls: ['./accordion.component.scss'],
})
export class AccordionComponent {
  @Input() id!: string;
  @Input() title: string | null | undefined;
  @Input() subtitle: string | null | undefined;
  @Input() cardClass = '';
}
