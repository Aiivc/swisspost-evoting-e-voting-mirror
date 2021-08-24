/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
// Expose jQuery in order to AngularJs can detect it
global.jQuery = global.$ = require('jquery');

global.angular = require('angular');
require('angular-resource');
require('angular-jwt');
require('angular-animate');
require('angular-aria');
require('angular-messages');
require('angular-ui-router');
require('angular-md5');
require('angular-sanitize');
require('angular-material');
require('angular-gettext');
require('ng-file-upload');
require('d3');
require('nvd3');
require('angular-nvd3');
require('autofill-event');
require('moment');
require('moment-timezone');
require('app-templates');
