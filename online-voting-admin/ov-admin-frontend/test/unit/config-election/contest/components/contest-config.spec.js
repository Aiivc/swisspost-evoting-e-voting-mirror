/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
const {getCompiledDirective} = require('../../../helpers');

describe('Contest config component', () => {

	let $rootScope;
	let $stateParams;
	let contestConstants;
	let translationService;
	let SystemInfo;
	let $window;
	let $httpBackend;

	let directive = `<contest-config ng-model="data" aform="aform" idiom="idiom" 
                        local-data="localData" update-questions-refs="updateQuestionsRefs">
                    </contest-config>`;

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

	it('should disable select', () => {
		const scope = $rootScope.$new();

		scope.idiom = 1;
		scope.creating = true;
		scope.data = [];
		scope.data[0] = {'status': 'Locked'};

		const elementUT = getCompiledDirective(directive, scope)[0];

		const selectMode = elementUT.querySelector('md-select[name="select"]');
		expect(angular.element(selectMode).attr('disabled')).toBe('disabled');
	});

	it('should not disable select', () => {
		const scope = $rootScope.$new();

		scope.idiom = 0;
		scope.creating = false;
		scope.data = [];
		scope.data[0] = {'status': 'new'};

		const elementUT = getCompiledDirective(directive, scope)[0];

		const selectMode = elementUT.querySelector('md-select[name="select"]');
		expect(angular.element(selectMode).attr('disabled')).toBeUndefined();
	});

	it('should display info in select mode', () => {
		const scope = $rootScope.$new();

		scope.localData = {
			modeContest: contestConstants.LISTS_AND_CANDIATES_MODES
		};

		const elementUT = getCompiledDirective(directive, scope)[0];

		const element = elementUT.querySelector('md-select[name="select"]');

		expect(element.querySelectorAll('md-option').length).toBe(3);
	});

	it('should display the contest config component for lists and candidates (with list rules and candidates rules)', () => {

		const scope = $rootScope.$new();

		scope.localData = {
			modeContest: contestConstants.LISTS_AND_CANDIATES_MODES,
			selectedMode: contestConstants.MODE_LC,
		};

		scope.idiom = 0;

		const elementUT = getCompiledDirective(directive, scope)[0];

		const listMin = elementUT.querySelector('input[name="config_list_min"]');
		expect(listMin.value).toBe('0');

		const listMax = elementUT.querySelector('input[name="config_list_max"]');
		expect(listMax.value).toBe('1');

		const candMin = elementUT.querySelector('input[name="config_candidate_min"]');
		expect(candMin.value).toBe('0');

		const candMax = elementUT.querySelector('input[name="config_candidate_max"]');
		expect(candMax.value).toBe('1');

		const candAccum = elementUT.querySelector('input[name="config_candidate_accumulation"]');
		expect(candAccum.value).toBe('1');

	});

	it('should display the contest config component for lists only ', () => {

		const scope = $rootScope.$new();

		scope.localData = {
			modeContest: contestConstants.LISTS_AND_CANDIATES_MODES,
			selectedMode: contestConstants.MODE_LIST_ONLY,
		};

		scope.idiom = 0;

		const elementUT = getCompiledDirective(directive, scope)[0];

		const listMin = elementUT.querySelector('input[name="config_list_min"]');
		expect(listMin.value).toBe('0');

		const listMax = elementUT.querySelector('input[name="config_list_max"]');
		expect(listMax.value).toBe('1');

		const candMin = elementUT.querySelector('input[name="config_candidate_min"]');
		expect(candMin).toBeNull();

		const candMax = elementUT.querySelector('input[name="config_candidate_max"]');
		expect(candMax).toBeNull();

		const candAccum = elementUT.querySelector('input[name="config_candidate_accumulation"]');
		expect(candAccum).toBeNull();

	});

	it('should display the contest config component for candidates only ', () => {

		const scope = $rootScope.$new();

		scope.localData = {
			modeContest: contestConstants.LISTS_AND_CANDIATES_MODES,
			selectedMode: contestConstants.MODE_CANDIDATE_ONLY,
		};

		scope.idiom = 0;

		const elementUT = getCompiledDirective(directive, scope)[0];

		const listMin = elementUT.querySelector('input[name="config_list_min"]');
		expect(listMin).toBeNull();

		const listMax = elementUT.querySelector('input[name="config_list_max"]');
		expect(listMax).toBeNull();

		const candMin = elementUT.querySelector('input[name="config_candidate_min"]');
		expect(candMin.value).toBe('0');

		const candMax = elementUT.querySelector('input[name="config_candidate_max"]');
		expect(candMax.value).toBe('1');

		const candAccum = elementUT.querySelector('input[name="config_candidate_accumulation"]');
		expect(candAccum.value).toBe('1');

	});

	it('should prevent changes in translations (idiom > 0)', () => {

		const scope = $rootScope.$new();

		scope.localData = {
			modeContest: contestConstants.LISTS_AND_CANDIATES_MODES,
			selectedMode: contestConstants.MODE_LC,
		};

		scope.idiom = 0;

		const elementUT = getCompiledDirective(directive, scope)[0];

		const listMin = elementUT.querySelector('input[name="config_list_min"]');
		expect(listMin.disabled).toBe(false);

		scope.idiom = 1;
		scope.$apply();

		expect(listMin.disabled).toBe(true);

	});

	it('should disable allow full blank checkbox', () => {
		const scope = $rootScope.$new();

		scope.idiom = 1;
		scope.data = [];
		scope.data[0] = {'status': 'Locked'};

		const elementUT = getCompiledDirective(directive, scope)[0];

		const element = elementUT.querySelector('md-checkbox[name="config_contest_blank"]');
		expect(angular.element(element).attr('disabled')).toBe('disabled');
	});

	it('should not disable allow full blank checkbox', () => {
		const scope = $rootScope.$new();

		scope.idiom = 0;
		scope.data = [];
		scope.data[0] = {'status': 'new'};

		const elementUT = getCompiledDirective(directive, scope)[0];

		const element = elementUT.querySelector('md-checkbox[name="config_contest_blank"]');
		expect(angular.element(element).attr('disabled')).toBeUndefined();
	});

	it('should custom blank respect maxlength for list only', () => {
		const scope = $rootScope.$new();

		scope.localData = {
			modeContest: contestConstants.LISTS_AND_CANDIATES_MODES,
			selectedMode: contestConstants.MODE_CANDIDATE_ONLY,
		};

		const elementUT = getCompiledDirective(directive, scope)[0];

		const customLists = elementUT.querySelector('input[name="custom_blank_lists"]');
		expect(customLists).toBeNull();

		const customCandidates = elementUT.querySelector('input[name="custom_blank_candidates"]');
		expect(customCandidates.maxLength).toBe(2000);
	});

	it('should custom blank respect maxlength for candidate only', () => {
		const scope = $rootScope.$new();

		scope.localData = {
			modeContest: contestConstants.LISTS_AND_CANDIATES_MODES,
			selectedMode: contestConstants.MODE_LIST_ONLY,
		};

		const elementUT = getCompiledDirective(directive, scope)[0];

		const customLists = elementUT.querySelector('input[name="custom_blank_lists"]');
		expect(customLists.maxLength).toBe(2000);

		const customCandidates = elementUT.querySelector('input[name="custom_blank_candidates"]');
		expect(customCandidates).toBeNull();
	});

	it('should custom blank respect maxlength for list and candidates', () => {
		const scope = $rootScope.$new();

		scope.localData = {
			modeContest: contestConstants.LISTS_AND_CANDIATES_MODES,
			selectedMode: contestConstants.MODE_LC,
		};

		const elementUT = getCompiledDirective(directive, scope)[0];

		const customLists = elementUT.querySelector('input[name="custom_blank_lists"]');
		expect(customLists.maxLength).toBe(2000);

		const customCandidates = elementUT.querySelector('input[name="custom_blank_candidates"]');
		expect(customCandidates.maxLength).toBe(2000);
	});

	/*MORE:
	it('should display language literals', () => {});
	*/

});
