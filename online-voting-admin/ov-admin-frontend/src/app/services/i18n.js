/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = function (gettextCatalog, translationService) {
	'use strict';

	var _ = require('lodash');
	var moment = require('moment');
	var i18nLoaded = false;
	var defaultLanguage = 'en_US';
	var availableLanguages = [];

	var languageMapping = function () {
		return languageMappingCache;
	};

	var languageMappingCache = {};

	var updateLanguageMappingCache = function () {
		languageMappingCache = {
			default: defaultLanguage,
		};
		_.each(availableLanguages, function (l) {
			languageMappingCache[l.code] = l.name;
		});
	};

	var selectedLanguage = _.find(availableLanguages, ['code', defaultLanguage]);

	var switchLanguage = function (lang) {
		selectedLanguage = lang;
		gettextCatalog.setCurrentLanguage(lang.code); //gettext only accepts lang or lang_Region
		return gettextCatalog
			.loadRemote('assets/lang/' + lang.code + '.json')
			.then(function () {
				updateLanguageMappingCache();
			});
	};

	var getCurrentLanguage = function () {
		return selectedLanguage;
	};

	var convertModificationDateInEntitiesFromData = function (data) {
		var wrapped;
		try {
			wrapped = angular.fromJson(data);

			_.map(wrapped.entities, function (el) {
				el.modificationDate = moment(el.modificationDate).format(
					'DD/MM/YYYY HH:mm',
				);
				return el;
			});
		} catch (e) {
			return data;
		}
		return wrapped;
	};

	var loadI18n = function () {
		var $http = angular.injector(['ng']).get('$http');
		var $q = angular.injector(['ng']).get('$q');
		var deferred;

		if (i18nLoaded) {
			return $q.resolve(null);
		}

		deferred = $q.defer();
		$http.get('i18n.json').then(
			function (response) {
				angular.extend(availableLanguages, response.data.languages);
				defaultLanguage = response.data.default;
				selectedLanguage = _.find(availableLanguages, [
					'code',
					defaultLanguage,
				]);
				switchLanguage(selectedLanguage).then(function () {
					i18nLoaded = true;
					deferred.resolve(response.data);
				});
			},
			function (data) {
				i18nLoaded = true;
				deferred.resolve();
			},
		);

		return deferred.promise;
	};

	var transformLanguageCode = function (code, countryFormat) {
		// specify countryFormat to true if you want to add the country code. e.g. 'en-US'
		// don't if you just need the lang code. e.g. 'en'
		try {
			var langCode;
			if (countryFormat) {
				langCode = code.replace('_', '-');
			} else {
				langCode = code.split('_')[0];
			}
			return langCode;
		} catch (e) {
			return '';
		}
	};

	var getContestLanguages = function () {
		var $http = angular.injector(['ng']).get('$http');
		var $q = angular.injector(['ng']).get('$q');
		var deferred;

		deferred = $q.defer();
		$http.get('contest-i18n.json').then(
			function (res) {
				deferred.resolve(res.data);
			},
			function (err) {
				deferred.reject(err);
			},
		);

		return deferred.promise;
	};

	var contestLanguagesMap = {};

	var mapContestLanguages = function (data) {
		for (var i = 0; i < data.contestLanguages.length; ++i) {
			contestLanguagesMap[data.contestLanguages[i].code] =
				data.contestLanguages[i].name;
		}
		return contestLanguagesMap;
	};

	return {
		switchLanguage: switchLanguage,
		availableLanguages: availableLanguages,
		getCurrentLanguage: getCurrentLanguage,
		convertModificationDateInEntitiesFromData: convertModificationDateInEntitiesFromData,
		loadI18n: loadI18n,
		languageMapping: languageMapping,
		transformLanguageCode: transformLanguageCode,
		getContestLanguages: getContestLanguages,
		contestLanguagesMap: contestLanguagesMap,
		mapContestLanguages: mapContestLanguages,
	};
};
