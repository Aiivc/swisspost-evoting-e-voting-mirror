/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.model.entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

/**
 * The Model Class User.
 */
@Entity
@Table(name = "ovc_user")
public class User implements java.io.Serializable {

	/**
	 * The Constant LEN_254.
	 */
	@Transient
	private static final int LEN_254 = 254;

	/**
	 * The Constant LEN_100.
	 */
	@Transient
	private static final int LEN_100 = 100;

	/**
	 * The Constant LEN_32.
	 */
	@Transient
	private static final int LEN_32 = 32;

	/**
	 * The Constant LEN_15.
	 */
	@Transient
	private static final int LEN_15 = 15;
	/**
	 * The Constant serialVersionUID.
	 */
	@Transient
	private static final long serialVersionUID = 2512037912788158013L;
	/**
	 * The id.
	 */
	@Id
	@Column(name = "id", length = LEN_32)
	private String id;
	/**
	 * The username.
	 */
	@Column(name = "username", nullable = false, length = LEN_254)
	private String username;
	/**
	 * The password.
	 */
	@Column(name = "password", nullable = false, length = LEN_32)
	private String password;
	/**
	 * The first name.
	 */
	@Column(name = "first_name", nullable = false, length = LEN_100)
	private String firstName;
	/**
	 * The last name.
	 */
	@Column(name = "last_name", nullable = false, length = LEN_100)
	private String lastName;
	/**
	 * The email.
	 */
	@Column(name = "email", nullable = true, length = LEN_254)
	private String email;
	/**
	 * The created.
	 */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "created_date", nullable = false, length = LEN_15)
	private Date created;
	/**
	 * The modified.
	 */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "modified_date", nullable = false, length = LEN_15)
	private Date modified;
	/**
	 * The enabled.
	 */
	@Column(name = "enabled", nullable = false)
	private int enabled;
	/**
	 * The salt.
	 */
	@Column(name = "salt", nullable = false, length = LEN_254)
	private String salt;
	@Column(name = "phone_number", nullable = true, length = LEN_32)
	private String phoneNumber;
	@Column(name = "additional_information", nullable = true, length = LEN_32)
	private String additionalInformation;
	@OneToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "role_id")
	private Role role;
	@Column(name = "password_activated", nullable = false)
	private int passwordActivated;

	/**
	 * Gets the id.
	 *
	 * @return Returns the id.
	 */
	public String getId() {
		return id;
	}

	/**
	 * Sets the id.
	 *
	 * @param id The id to set.
	 */
	public void setId(final String id) {
		this.id = id;
	}

	/**
	 * Gets the username.
	 *
	 * @return Returns the username.
	 */

	public String getUsername() {
		return username;
	}

	/**
	 * Sets the username.
	 *
	 * @param username The username to set.
	 */
	public void setUsername(final String username) {
		this.username = username;
	}

	/**
	 * Gets the password.
	 *
	 * @return Returns the password.
	 */

	public String getPassword() {
		return password;
	}

	/**
	 * Sets the password.
	 *
	 * @param password The password to set.
	 */
	public void setPassword(final String password) {
		this.password = password;
	}

	/**
	 * Gets the first name.
	 *
	 * @return Returns the firstName.
	 */
	public String getFirstName() {
		return firstName;
	}

	/**
	 * Sets the first name.
	 *
	 * @param firstName The firstName to set.
	 */
	public void setFirstName(final String firstName) {
		this.firstName = firstName;
	}

	/**
	 * Gets the last name.
	 *
	 * @return Returns the lastName.
	 */
	public String getLastName() {
		return lastName;
	}

	/**
	 * Sets the last name.
	 *
	 * @param lastName The lastName to set.
	 */
	public void setLastName(final String lastName) {
		this.lastName = lastName;
	}

	/**
	 * Gets the email.
	 *
	 * @return Returns the email.
	 */
	public String getEmail() {
		return email;
	}

	/**
	 * Sets the email.
	 *
	 * @param email The email to set.
	 */
	public void setEmail(final String email) {
		this.email = email;
	}

	/**
	 * Gets the created.
	 *
	 * @return Returns the created.
	 */
	public Date getCreated() {
		return new Date(created.getTime());
	}

	/**
	 * Sets the created.
	 *
	 * @param created The created to set.
	 */
	public void setCreated(final Date created) {
		this.created = new Date(created.getTime());
	}

	/**
	 * Gets the modified.
	 *
	 * @return Returns the modified.
	 */
	public Date getModified() {
		return new Date(modified.getTime());
	}

	/**
	 * Sets the modified.
	 *
	 * @param modified The modified to set.
	 */
	public void setModified(final Date modified) {
		this.modified = new Date(modified.getTime());
	}

	/**
	 * Checks if is enabled.
	 *
	 * @return Returns the enabled.
	 */
	public boolean isEnabled() {
		return enabled == 1;
	}

	/**
	 * Sets the enabled.
	 *
	 * @param enabled The enabled to set.
	 */
	public void setEnabled(final boolean enabled) {
		this.enabled = enabled ? 1 : 0;
	}

	/**
	 * Gets the salt.
	 *
	 * @return Returns the salt.
	 */
	public String getSalt() {
		return salt;
	}

	/**
	 * Sets the salt.
	 *
	 * @param salt The salt to set.
	 */
	public void setSalt(final String salt) {
		this.salt = salt;
	}

	/**
	 * Hash code.
	 *
	 * @return the int
	 * @see java.lang.Object#hashCode()
	 */
	@Override
	public int hashCode() {
		final int prime = 31;
		final int result = 1;
		return prime * result + ((id == null) ? 0 : id.hashCode());
	}

	/**
	 * Equals.
	 *
	 * @param obj the obj
	 * @return true, if successful
	 * @see java.lang.Object#equals(java.lang.Object)
	 */
	@Override
	public boolean equals(final Object obj) {

		boolean equals = true;

		if (this == obj) {
			equals = true;
		} else if (id == null || obj == null || getClass() != obj.getClass()) {
			equals = false;
		} else {
			final User other = (User) obj;

			if (!id.equals(other.id)) {
				equals = false;
			}
		}

		return equals;
	}

	public Role getRole() {
		return role;
	}

	public void setRole(final Role role) {
		this.role = role;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(final String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public String getAdditionalInformation() {
		return additionalInformation;
	}

	public void setAdditionalInformation(final String additionalInformation) {
		this.additionalInformation = additionalInformation;
	}

	public boolean isPasswordActivated() {
		return passwordActivated == 1;
	}

	public void setPasswordActivated(final boolean passwordActivated) {
		this.passwordActivated = passwordActivated == true ? 1 : 0;
	}
}
