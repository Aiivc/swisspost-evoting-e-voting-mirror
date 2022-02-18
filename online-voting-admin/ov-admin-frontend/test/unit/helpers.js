/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
const getCompiledDirective = (template, scope) => {

	let $compile;
	let $rootScope;

	inject((_$compile_, _$rootScope_) => {

		$compile = _$compile_;
		$rootScope = _$rootScope_;

	});

	if (!scope) {

		scope = $rootScope.$new();

	}

	const element = angular.element(template);
	const compiledElement = $compile(element)(scope);

	scope.$apply();

	return compiledElement;

};

module.exports = {
	getCompiledDirective,
};
