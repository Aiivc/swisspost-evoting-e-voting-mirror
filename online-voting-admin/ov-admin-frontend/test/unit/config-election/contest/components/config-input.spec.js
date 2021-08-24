/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
const {getCompiledDirective} = require('../../../helpers');

describe('Config input component', () => {

	let $rootScope;
	let $stateParams;
	let contestConstants;
	let translationService;

	let directive = `<config-input name="config-input" 
                                class="config-input-number"
                                ng-model="localData"
                                label="{{'Minimum choices required' |translate }}"
                                form="aform"
                                disabled="data.status==='Locked' || idiom > 0" >
                    <span translate>It is the minimum number of choices that the voter will be required to make when voting. Please introduce a value between 0 and the <i>Maximum choices allowed</i>.</span>
                    </config-input>`;

	/**
	 * Init module
	 */
	beforeEach(angular.mock.module('app.services'));
	beforeEach(angular.mock.module('app.templates'));
	beforeEach(angular.mock.module('app.directives'));
	beforeEach(angular.mock.module('app.contests'));

	/**
	 * Inject dependencies
	 */
	beforeEach(inject((_$rootScope_, _$stateParams_, _translationService_, _contestConstants_) => {

		$rootScope = _$rootScope_;
		$stateParams = _$stateParams_;
		translationService = _translationService_;
		contestConstants = _contestConstants_;

	}));

	it('should display the data in input', () => {

		const scope = $rootScope.$new();

		scope.localData = '1';
		scope.idiom = 0;

		const elementUT = getCompiledDirective(directive, scope)[0];

		const valueMin = elementUT.querySelector('input[name="config-input"]');
		expect(valueMin.value).toBe('1');
	});

	it('should disable the config input', () => {
		const scope = $rootScope.$new();
		scope.data = [];
		scope.localData = '1';
		scope.data[0] = {'status': 'new'};
		scope.idiom = 1;

		const elementUT = getCompiledDirective(directive, scope)[0];

		const valueMin = elementUT.querySelector('input[name="config-input"]');
		expect(valueMin.disabled).toBe(true);
	});

	it('should not disable the config input', () => {
		const scope = $rootScope.$new();
		scope.data = [];
		scope.localData = '1';
		scope.data[0] = {'status': 'new'};
		scope.idiom = 0;

		const elementUT = getCompiledDirective(directive, scope)[0];

		const valueMin = elementUT.querySelector('input[name="config-input"]');
		expect(valueMin.disabled).toBe(false);
	});

	/*MORE:
	it('should config input respect the min', () => {});
	it('should config input respect the pattern', () => {});*/
});
