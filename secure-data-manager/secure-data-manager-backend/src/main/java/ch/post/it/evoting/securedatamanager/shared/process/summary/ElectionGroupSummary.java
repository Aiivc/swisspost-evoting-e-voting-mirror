/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.summary;

import java.util.List;

/**
 * Summary of the election group.
 *
 * @param electionGroupId          the election group identifier.
 * @param electionGroupDescription the election group description.
 * @param domainOfInfluence        the domain of influence.
 * @param countingCircles          the list of counting circles.
 * @param elections                the list of elections.
 */
public record ElectionGroupSummary(String electionGroupId, List<Description> electionGroupDescription, int electionGroupPosition,
								   String domainOfInfluence, List<String> countingCircles, List<ElectionSummary> elections) {

}
