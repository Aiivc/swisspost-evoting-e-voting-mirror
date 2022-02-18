/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import java.util.Date;
import java.util.LinkedHashSet;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import ch.post.it.evoting.backoffice.election.information.commons.translation.Translatable;

@Entity
@Table(name = "ovc_attribute")
public class Attribute implements java.io.Serializable, Translatable, Comparable<Attribute> {

	private static final long serialVersionUID = 2725046520437277855L;

	@Transient
	private static final int LEN_15 = 15;

	@Transient
	private static final int LEN_32 = 32;

	@Transient
	private static final int LEN_50 = 50;

	/**
	 * The structure-related attributes (child attributes)
	 */
	@ManyToMany(cascade = { CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH })
	@JoinTable(name = "ovc_structure_relation", joinColumns = @JoinColumn(name = "attribute_id", nullable = false, referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "related_attribute_id", nullable = false, referencedColumnName = "id"))
	private final Set<Attribute> structureRelations = new LinkedHashSet<>();

	@Transient
	private String languageTag;

	@Id
	@Column(name = "id", length = LEN_32)
	private String id;

	@Column(name = "correctness", columnDefinition = "int default 0")
	private Integer correctness;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "created_date", nullable = false, length = LEN_15)
	private Date created;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "last_modified_date", nullable = false, length = LEN_15)
	private Date modified;

	@Column(name = "position_order", nullable = false)
	private Integer order;

	@Column(name = "alias", length = LEN_50)
	private String alias;

	@ManyToOne(optional = false, fetch = FetchType.EAGER)
	@JoinColumn(name = "contest_id", nullable = false)
	private Contest contest;

	@Column(name = "extra_data_type", nullable = false, length = LEN_32)
	private String extraDataType;

	@OneToMany(mappedBy = "attribute", cascade = { CascadeType.DETACH, CascadeType.MERGE, CascadeType.PERSIST,
			CascadeType.REFRESH }, orphanRemoval = true)
	private Set<AttributeData> attributeData = new LinkedHashSet<>();

	public String getId() {
		return id;
	}

	public void setId(final String id) {
		this.id = id;
	}

	public String getAlias() {
		return alias;
	}

	public void setAlias(final String alias) {
		this.alias = alias;
	}

	public Boolean isCorrectness() {
		return correctness != null && correctness.equals(1);
	}

	public String getExtraDataType() {
		return extraDataType;
	}

	public void setExtraDataType(final String extraDataType) {
		this.extraDataType = extraDataType;
	}

	public Contest getContest() {
		return contest;
	}

	public void setContest(final Contest contest) {
		this.contest = contest;
	}

	public Integer getCorrectness() {
		return correctness;
	}

	public void setCorrectness(final Boolean correctness) {
		this.correctness = correctness != null && correctness ? Integer.valueOf(1) : Integer.valueOf(0);
	}

	public void setCorrectness(final Integer correctness) {
		this.correctness = correctness;
	}

	public Date getCreated() {
		return new Date(created.getTime());
	}

	public void setCreated(final Date created) {
		this.created = new Date(created.getTime());
	}

	public Date getModified() {
		return new Date(modified.getTime());
	}

	public void setModified(final Date modified) {
		this.modified = new Date(modified.getTime());
	}

	public Integer getOrder() {
		return order;
	}

	public void setOrder(final Integer order) {
		this.order = order;
	}

	public Set<AttributeData> getAttributeData() {
		return attributeData;
	}

	public void setAttributeData(final Set<AttributeData> attributeData) {
		this.attributeData = attributeData;
	}

	public Set<Attribute> getStructureRelations() {
		return structureRelations;
	}

	public void addStructureRelations(final Set<Attribute> structureRelations) {

		this.structureRelations.addAll(structureRelations);
	}

	@Override
	public String getLanguageTag() {
		return languageTag;
	}

	@Override
	public void setLanguageTag(final String languageTag) {
		this.languageTag = languageTag;
	}

	@Override
	public int compareTo(final Attribute other) {
		final Integer otherOrderInt = other.getOrder();
		final Integer thisOrderInt = getOrder();
		return thisOrderInt.compareTo(otherOrderInt);
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		return result;
	}

	@Override
	public boolean equals(final Object obj) {
		boolean equals = true;

		if (this == obj) {
			equals = true;
		} else if (id == null || obj == null || getClass() != obj.getClass()) {
			equals = false;
		} else {
			final Attribute other = (Attribute) obj;

			if (!id.equals(other.id)) {
				equals = false;
			}
		}

		return equals;
	}
}
