/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
/* global require */
/* global OV */

const createConfirmMessageAlgorithm = require("../algorithm/create-confirm-message");
const {validateUUID} = require("../validations/validations");
const {serializeGroupElement} = require("../model/primitives-serializer");

module.exports = (function () {
  'use strict';

  const XMLHttpRequest = XMLHttpRequest || require('xhr2');
  const Q = require('q');
  const config = require('./config.js');
  const session = require('./session.js');

  const jsonparse = function (x) {
    try {
      return JSON.parse(x);
    } catch (ignore) {
      return {};
    }
  };

  const createConfirmRequest = function (ballotCastingKey) {

    // generate confirmation key
    const primitivesParams = session('primitivesParams');

    const confirmationKey = createConfirmMessageAlgorithm.createConfirmMessage(
      {
        encryptionGroup: primitivesParams.encryptionGroup,
        electionEventId: validateUUID(session('voterAuthenticationData').electionEventId),
        characterLengthOfTheBallotCastingKey: 9
      },
      ballotCastingKey,
      session('verificationCardSecretKey')
    );

    const serializedConfirmationKey = serializeGroupElement(confirmationKey);

    // prepare and return request

    return {
      contextIds: {
        electionEventId: session('voterAuthenticationData').electionEventId,
        verificationCardSetId: session('voterAuthenticationData').verificationCardSetId,
        verificationCardId: session('voterAuthenticationData').verificationCardId
      },
      element: serializedConfirmationKey
    }
  };

  const processConfirm = function (deferred, response) {
    try {
      deferred.resolve(response);
    } catch (e) {
      deferred.reject(e.message);
    }
  };

  // generate the confirmation request and send it to the voting server

  const confirmVote = function (ballotCastingKey) {
    const deferred = Q.defer();

    const confirmRequestData = createConfirmRequest(ballotCastingKey);

    // send confirmation

    const endpoint = config('endpoints.confirmations')
      .replace('{electionEventId}', session('voterAuthenticationData').electionEventId)
      .replace('{verificationCardSetId}', session('voterAuthenticationData').verificationCardSetId)
      .replace('{credentialId}', session('voterAuthenticationData').credentialId)
      .replace('{verificationCardId}', session('voterAuthenticationData').verificationCardId);

    const xhr = new XMLHttpRequest();
    xhr.open('POST', config('host') + endpoint);
    xhr.onreadystatechange = function () {
      if (xhr.readyState === 4) {
        if (xhr.status === 200) {
          processConfirm(deferred, JSON.parse(this.responseText));
        } else {
          let response = jsonparse(this.responseText);
          if (!response || typeof response !== 'object') {
            response = {};
          }
          response.httpStatus = xhr.status;
          response.httpStatusText = xhr.statusText;
          deferred.reject(response);
        }
      }
    };
    xhr.onerror = function () {
      try {
        deferred.reject(xhr.status);
      } catch (e) {
        //This block is intentionally left blank
      }
    };
    xhr.setRequestHeader('Accept', 'application/json');
    xhr.setRequestHeader('Content-Type', 'application/json;charset=UTF-8');
    xhr.send(JSON.stringify(confirmRequestData));

    return deferred.promise;
  };

  return {
    confirmVote: confirmVote
  };
})();
