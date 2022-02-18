/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.transformer;

import static java.util.stream.Collectors.toList;
import static org.springframework.util.ObjectUtils.isEmpty;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.model.entity.Attribute;
import ch.post.it.evoting.backoffice.election.information.model.entity.Option;
import ch.post.it.evoting.backoffice.election.information.model.entity.PrimaryKeyGenerator;
import ch.post.it.evoting.backoffice.election.information.model.entity.Question;

/**
 * Generates voting options.
 * <p>
 * Each <code>Option</code> is associated to its corresponding attribute.
 */
@Component
public class OptionsGenerator {

	/**
	 * Generates a list of options given the attributes which are related to them.
	 *
	 * @param optionAttributes the attributes.
	 * @return the options list.
	 */
	public List<Option> generate(final Question question, final List<Attribute> optionAttributes, final String acummulation) {

		final List<Option> options = new ArrayList<>();

		final int numberOfOptionsNeeded = Integer.parseInt(acummulation);

		for (final Attribute optionAttribute : optionAttributes) {
			options.addAll(getOrCreateOptions(question, optionAttribute, numberOfOptionsNeeded));
		}

		return options;
	}

	/**
	 * Generates a list of options given the blank attribute and related params.
	 *
	 * @param blankAttribute the blank attributes.
	 * @param max            the maximum number of selections.
	 * @param min            the minimum number of selections.
	 * @param fullBlank      whether the contest is configured with full blank or not.
	 * @return the blank options list.
	 */
	public List<Option> generateBlanks(final Question question, final Attribute blankAttribute, final String max, final String min, final String fullBlank) {

		final int maxSelections = Integer.parseInt(max);
		final int minSelections = Integer.parseInt(min);

		final int numberOfBlanksNeeded = Boolean.parseBoolean(fullBlank) ? maxSelections : maxSelections - minSelections;

		return getOrCreateOptions(question, blankAttribute, numberOfBlanksNeeded);
	}

	/**
	 * Generates a list of options given the write in attribute and related params.
	 *
	 * @param writeInAttribute the blank attributes.
	 * @param max              the maximum number of selections.
	 * @param writeIn          indicates if write in options are needed for this question.
	 * @return the blank options list.
	 */
	public List<Option> generateWriteIns(final Question question, final Attribute writeInAttribute, final String max, final String writeIn) {

		final List<Option> writeIns = new ArrayList<>();

		if (Boolean.parseBoolean(writeIn)) {
			final int numberOfOptionsNeeded = Integer.parseInt(max);

			return getOrCreateOptions(question, writeInAttribute, numberOfOptionsNeeded);
		}

		return writeIns;
	}

	private List<Option> getOrCreateOptions(final Question question, final Attribute attribute, final int numberOfOptionsNeeded) {

		final List<Option> options = new ArrayList<>();

		List<Option> existingOptions = question.getOptions().stream().filter(o -> o.getAttribute().equals(attribute)).collect(toList());

		if (isEmpty(existingOptions)) {
			existingOptions = Collections.emptyList();
		}

		final Iterator<Option> optionIterator = existingOptions.iterator();

		int optionsNeeded = numberOfOptionsNeeded;

		while (optionsNeeded > 0) {
			if (optionIterator.hasNext()) {
				options.add(optionIterator.next());
			} else {
				options.add(createOption(attribute));
			}
			optionsNeeded--;
		}

		return options;
	}

	private Option createOption(final Attribute attribute) {
		final Calendar now = Calendar.getInstance();
		final Option option = new Option();
		option.setId(PrimaryKeyGenerator.generate());
		option.setAttribute(attribute);
		option.setCreated(now.getTime());
		option.setModified(now.getTime());

		return option;
	}
}
