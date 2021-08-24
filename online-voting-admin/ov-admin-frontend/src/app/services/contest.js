/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = function (
	$http,
	ElectionEvent,
	translationService,
	i18nService,
	contestConstants,
) {
	'use strict';

	var remove = function (electionEventId, idsToRemove, ignoreLocked) {
		return $http({
			url:
				'/ov-configuration/api/election_events/' +
				electionEventId +
				'/contests',
			method: 'DELETE',
			data: {
				idsToRemove: idsToRemove,
				ignoreLocked: ignoreLocked,
			},
		});
	};

	var getContestTypes = function () {
		return {
			options: {
				strings: {
					'contest.type.title': translationService.gettext('Options'),
					'contest.type.title.short': translationService.gettext('Options'),
					'contest.type.title.plural': translationService.gettext('Contests'),
					'contest.locked': translationService.gettext('Contest locked.'),
					'contest.new.placeholder.title': translationService.gettext(
						'New contest',
					),
					'contest.no.longer.exists': translationService.gettext(
						'Contest no longer exists.',
					),
					'contest.lock.failed': translationService.gettext(
						'Contest not locked. Please make sure that you have defined questions and answers in the contest.',
					),
					'contest.lock.error': translationService.gettext(
						'Error locking contest',
					),
					'contest.lock.confirmation': translationService.gettext(
						'Do you really want to save and lock this contest?',
					),
					'contest.unlock.success': translationService.gettext(
						'Contest unlocked.',
					),
					'contest.update.success': translationService.gettext(
						'Contest updated successfully.',
					),
					'contest.save.failed': translationService.gettext(
						'Error saving contest.',
					),
					'contest.save.success': translationService.gettext('Contest saved.'),
					'contest.delete.warning': translationService.gettext(
						'Do you really want to delete this contest?',
					),
					'contest.delete.warning.title': translationService.gettext(
						'Delete contest',
					),
					'contest.delete.warning.confirm': translationService.gettext(
						'Do you really want to delete it?',
					),
					'contest.delete.binding.warning': translationService.gettext(
						'This contest is connected to one or more entities.',
					),
					'contest.delete.success': translationService.gettext(
						'Contest deleted',
					),
					'contest.delete.error': translationService.gettext(
						'Error deleting contest.',
					),
					'contest.missing.title.error': translationService.gettext(
						'Please input the title for this contest.',
					),
					'contest.missing.alias.error': translationService.gettext(
						'Please input the alias for this contest.',
					),
					'contest.missing.mode.error': translationService.gettext(
						'Please select the mode for this contest.',
					),
					'contest.cannot.update.locked': translationService.gettext(
						'Contest is already locked',
					),
					'contest.cannot.delete.locked': translationService.gettext(
						'Cannot delete contest because it is locked.',
					),
					'contest.cannot.delete.locked.ballots': translationService.gettext(
						'Cannot delete contest because it is bound to locked ballots.',
					),
					'contest.missing.attribute.alias.error': translationService.gettext(
						'Please input the alias',
					),
					'contest.missing.attribute.name.error': translationService.gettext(
						'Please input the name',
					),
					'contest.missing.child.alias.error': translationService.gettext(
						'Please input the alias',
					),
					'contest.missing.child.name.error': translationService.gettext(
						'Please input the name',
					),
					'contest.unique.alias.error': translationService.gettext(
						'This Alias already exists. Please provide another one.',
					),
					'contest.cannot.lock.validation.error': translationService.gettext(
						'Contest not locked. Please make sure that there are questions and answers defined.',
					),
				},
				resourceParam: contestConstants.OPTIONS,
				resourceType: 'OPTIONS',
			},
			listsAndCandidates: {
				strings: {
					'contest.type.title': translationService.gettext(
						'List and Candidates',
					),
					'contest.type.title.short': translationService.gettext(
						'List and Candidates',
					),
					'contest.type.title.plural': translationService.gettext('Contests'),
					'contest.locked': translationService.gettext('Contest locked.'),
					'contest.new.placeholder.title': translationService.gettext(
						'New contest',
					),
					'contest.no.longer.exists': translationService.gettext(
						'Contest no longer exists.',
					),
					'contest.lock.failed': translationService.gettext(
						'Contest not locked. Please make sure that you have defined questions and answers in the contest.',
					),
					'contest.lock.error': translationService.gettext(
						'Error locking contest',
					),
					'contest.lock.confirmation': translationService.gettext(
						'Do you really want to save and lock this contest?',
					),
					'contest.unlock.success': translationService.gettext(
						'Contest unlocked.',
					),
					'contest.update.success': translationService.gettext(
						'Contest updated successfully.',
					),
					'contest.save.failed': translationService.gettext(
						'Error saving contest.',
					),
					'contest.save.success': translationService.gettext('Contest saved.'),
					'contest.delete.warning': translationService.gettext(
						'Do you really want to delete this contest?',
					),
					'contest.delete.warning.title': translationService.gettext(
						'Delete contest',
					),
					'contest.delete.warning.confirm': translationService.gettext(
						'Do you really want to delete it?',
					),
					'contest.delete.binding.warning': translationService.gettext(
						'This contest is connected to one or more entities.',
					),
					'contest.delete.success': translationService.gettext(
						'Contest deleted',
					),
					'contest.delete.error': translationService.gettext(
						'Error deleting contest.',
					),
					'contest.missing.title.error': translationService.gettext(
						'Please input the title for this contest.',
					),
					'contest.missing.alias.error': translationService.gettext(
						'Please input the alias for this contest.',
					),
					'contest.missing.mode.error': translationService.gettext(
						'Please select the mode for this contest.',
					),
					'contest.cannot.update.locked': translationService.gettext(
						'Contest is already locked',
					),
					'contest.cannot.delete.locked': translationService.gettext(
						'Cannot delete contest because it is locked.',
					),
					'contest.cannot.delete.locked.ballots': translationService.gettext(
						'Cannot delete contest because it is bound to locked ballots.',
					),
					'contest.missing.attribute.alias.error': translationService.gettext(
						'Please input the alias',
					),
					'contest.missing.attribute.name.error': translationService.gettext(
						'Please input the name',
					),
					'contest.missing.child.alias.error': translationService.gettext(
						'Please input the alias',
					),
					'contest.missing.child.name.error': translationService.gettext(
						'Please input the name',
					),
					'contest.unique.alias.error': translationService.gettext(
						'This Alias already exists. Please provide another one.',
					),
					'contest.cannot.lock.validation.error': translationService.gettext(
						'Contest not locked. Please make sure that there are as many lists and/or candidates defined as the Minimum choices required.',
					),
				},
				resourceParam: contestConstants.LC,
				resourceType: 'LISTANDCANDIDATES',
			},
			common: {
				strings: {
					'contest.changeLang.alert.body': translationService.gettext(
						'The form contains invalid fields. To be able to edit other languages, please provide a valid input for all the fields.',
					),
				},
			},
		};
	};

	var getLocales = function (electionEventId) {
		return ElectionEvent.getLocales({
			electionEventId: electionEventId,
		});
	};

	return {
		remove: remove,
		getContestTypes: getContestTypes,
		getLocales: getLocales,
	};
};
