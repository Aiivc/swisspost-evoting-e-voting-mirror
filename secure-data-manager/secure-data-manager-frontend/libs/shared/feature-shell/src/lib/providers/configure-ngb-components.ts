/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */

import {NgbModalConfig, NgbProgressbarConfig} from '@ng-bootstrap/ng-bootstrap';

export const configureNgbComponents =
  (progressbarConfig: NgbProgressbarConfig, modalConfig: NgbModalConfig) =>
  () => {
    progressbarConfig.animated = true;
    progressbarConfig.striped = true;
    progressbarConfig.showValue = true;
    progressbarConfig.type = 'info';
    progressbarConfig.height = '2rem';

    modalConfig.keyboard = false;
    modalConfig.backdrop = 'static';
    modalConfig.size = 'lg';
  };
