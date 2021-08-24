/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = /*@ngInject*/ function ($injector) {
	'use strict';

	var injector = {
		request: function (config) {
			var i18nService = $injector.get('i18nService');
			var selectedLanguage = i18nService.getCurrentLanguage();
			// if there is a language send it back
			if (selectedLanguage && selectedLanguage.code) {
				config.headers['Accept-Language'] = selectedLanguage.code;
			}

			return config;
		},
		response: function (response) {
			return response;
		},
	};

	return injector;
};
