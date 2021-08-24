/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
/**
 * Service that performs the locking of some or all entities of a particular type.
 */
var _ = require('lodash');

module.exports = function ($q, translationService, modal, toast) {
	'use strict';

	/**
	 * Lock one or more entities.
	 *
	 * @param singularName the name of one entity to use in messages
	 * @param pluralName the name of several entities to use in messages
	 * @param electionEventId the ID of the related election event
	 * @param entities the items that need to be locked
	 * @param entityResource the $resource that manages the entities to be locked
	 * @param event the event that started the lock request
	 * @param isLockAll whether all entities of this kind are being locked
	 */
	function lock(
		singularName,
		entityPlural,
		electionEventId,
		entities,
		entityResource,
		event,
		isLockAll,
	) {
		var idsToLock = _.map(entities, 'resourceId');

		var warningMessage = isLockAll
			? translationService.getString(
				translationService.gettext(
					'Do you really want to lock all {{entityPlural}}?',
				),
				{entityPlural: entityPlural},
			)
			: translationService.getString(
				translationService.gettext(
					'Do you really want to lock {{numItems}} {{ name }}?',
				),
				{
					numItems: idsToLock.length,
					name: idsToLock.length > 1 ? entityPlural : singularName,
				},
			);
		var title = isLockAll
			? translationService.getString(
				translationService.gettext('Lock all {{entityPlural}}'),
				{entityPlural: entityPlural},
			)
			: translationService.getString(
				translationService.gettext('Lock {{entityPlural}}'),
				{entityPlural: entityPlural},
			);
		var confirm = modal.confirm(title, warningMessage, event);
		modal.show(confirm).then(
			function () {
				var stats = {
					nonReadyEntities: [],
					numNotFoundEntities: 0,
					numLockedEntities: 0,
					retryableEntities: [],
				};

				// Process each entity and make its response a promise.
				var responses = entities.map(function (entity) {
					// Create a deferred response that will never be rejected
					// so that $q.all will always be executed.
					return createEntityLockPromise(
						entityResource,
						entity,
						electionEventId,
						stats,
					);
				});

				// Once all requests are finished, check whether any requests should be retried.
				$q.all(responses).then(function (data) {
					var retrialResponses = stats.retryableEntities.map(function (entity) {
						return createEntityLockPromise(
							entityResource,
							entity,
							electionEventId,
							stats,
						);
					});

					// Once all retrials are done, display the results.
					$q.all(retrialResponses).then(function (data) {
						showResults(entities, entityPlural, stats, isLockAll);
					});
				});
			},
			function () {
				// do nothing
			},
		);
	}

	/**
	 * Lock all entities.
	 * @param singularName the name of one entity to use in messages
	 * @param pluralName the name of several entities to use in messages
	 * @param electionEventId the ID of the related election event
	 * @param entityResource the $resource that manages the entities to be locked
	 * @param event the event that started the lock request
	 */
	function lockAll(
		singularName,
		pluralName,
		electionEventId,
		entityResource,
		event,
	) {
		toast.show(
			translationService.getString(
				translationService.gettext('Finding {{ pluralName }} to lock...'),
				{pluralName: pluralName},
			),
		);
		// Get all entities.
		entityResource.getAll(
			{
				electionEventId: electionEventId,
			},
			function (data) {
				// Lock them one by one.
				lock(
					singularName,
					pluralName,
					electionEventId,
					data.entities,
					entityResource,
					event,
					true,
				);
			},
			function (error) {
				console.log(error);
				toast.simple(
					translationService.getString(
						translationService.gettext(
							'All {{ pluralName }} could not be locked',
						),
						{
							pluralName: pluralName,
						},
					),
				);
			},
		);
	}

	/**
	 * Try to lock the entity and return a promise about it.
	 *
	 * Please note that the $resource $promise cannot be used
	 * as it returns `reject`s for failed requests, which
	 * would prevent the use of $q.all.
	 *
	 * @param {object} entity the entity to lock
	 * @param {object} stats an object with statistics about all entities, to be updated with this one's progress
	 */
	function createEntityLockPromise(
		entityResource,
		entity,
		electionEventId,
		stats,
	) {
		var deferred = $q.defer();

		var status = entity.status;
		if (status === 'Locked') {
			// This entity is already locked.
			// Return a rejected promise.
			deferred.resolve();
		} else {
			// Show the transitional status.
			entity.status = 'Locking...';
			// Try to lock the entity.
			entityResource.update(
				{
					electionEventId: electionEventId,
					key: 'lock',
				},
				{
					idsToLock: [entity.resourceId],
					ignoreDeleted: true,
					ignoreNotBoundToLockedEntities: true,
				},
				function (data) {
					// The request 'suceeded' (it returned 2xx). Check the results.
					if (data.numberOfEntitiesNotFound > 0) {
						// The entity was not found
						stats.numNotFoundEntities += data.numberOfEntitiesNotFound;
						// Restore the previous status.
						entity.status = status;

						deferred.resolve();
					} else if (data.numberOfEntitiesNotReady > 0) {
						// The entity is not ready
						// Restore the previous status.
						entity.status = status;
						stats.nonReadyEntities = stats.nonReadyEntities.concat(
							data.idsNotReady,
						);

						deferred.resolve();
					} else {
						// Entity successfully locked.
						// Update status.
						entity.status = 'Locked';
						++stats.numLockedEntities;
						// Remove from non-ready entities, if this is a retrial.
						var index = stats.nonReadyEntities.indexOf(entity.resourceId);
						if (index !== -1) {
							stats.nonReadyEntities.splice(index, 1);
						}

						deferred.resolve();
					}
				},
				function (error) {
					// The request failed.
					// Restore the previous status.
					entity.status = status;

					if (error.data.idsNotReady) {
						// Keep track of any eventual non-ready entities.
						stats.nonReadyEntities = stats.nonReadyEntities.concat(
							error.data.idsNotReady,
						);
					}

					if (error.status === 502 || error.status === 404) {
						// The request timed out. Add it for retrial.
						stats.retryableEntities.push(entity);
					}

					deferred.resolve(error);
				},
			);
		}

		return deferred.promise;
	}

	/**
	 * Display stats about a mass-lock procedure.
	 * @param {array} entities the entities the lock has been attempted on
	 * @param {string} pluralName the denomination of a set of entities
	 * @param {object} stats stats about the operation
	 * @param {boolean} isLockAll whether all entities in the repository were being locked
	 */
	function showResults(entities, pluralName, stats, isLockAll) {
		var lockMessage;
		if (stats.numLockedEntities > 0) {
			if (lockAll && stats.numLockedEntities - entities.length === 0) {
				lockMessage = translationService.getString(
					translationService.gettext('All {{ pluralName }} were locked.'),
					{
						pluralName: pluralName,
					},
				);
			} else {
				lockMessage = translationService.getString(
					translationService.gettext(
						'{{locked}} out of {{total}} {{ entityName }} locked.',
					),
					{
						locked: stats.numLockedEntities,
						total: entities.length,
						entityName: pluralName,
					},
				);
			}
		} else {
			lockMessage = translationService.getString(
				translationService.gettext('No {{ entityName }} were locked.'),
				{
					entityName: pluralName,
				},
			);
		}

		if (stats.nonReadyEntities.length > 0) {
			lockMessage +=
				'. ' +
				translationService.getString(
					translationService.gettext(
						'Please make sure that you have locked any other related entities.',
					),
				);
			toast.simple(lockMessage, translationService.gettext('OK'));
		} else {
			toast.show(lockMessage);
		}
	}

	return {
		lock: lock,
		lockAll: lockAll,
	};
};
