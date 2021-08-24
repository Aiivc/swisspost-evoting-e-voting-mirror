/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authorization.rest.bean;

/**
 * The Class UpdateProfileRequest.
 */
public class UpdateProfileRequest {

	/**
	 * The current password.
	 */
	private String currentPassword;

	/**
	 * The new password.
	 */
	private String newPassword;

	/**
	 * The confirm new password.
	 */
	private String confirmNewPassword;

	/**
	 * Gets the current password.
	 *
	 * @return Returns the currentPassword.
	 */
	public String getCurrentPassword() {
		return currentPassword;
	}

	/**
	 * Sets the current password.
	 *
	 * @param currentPassword The currentPassword to set.
	 */
	public void setCurrentPassword(final String currentPassword) {
		this.currentPassword = currentPassword;
	}

	/**
	 * Gets the new password.
	 *
	 * @return Returns the newPassword.
	 */
	public String getNewPassword() {
		return newPassword;
	}

	/**
	 * Sets the new password.
	 *
	 * @param newPassword The newPassword to set.
	 */
	public void setNewPassword(final String newPassword) {
		this.newPassword = newPassword;
	}

	/**
	 * Gets the confirm new password.
	 *
	 * @return Returns the confirmNewPassword.
	 */
	public String getConfirmNewPassword() {
		return confirmNewPassword;
	}

	/**
	 * Sets the confirm new password.
	 *
	 * @param confirmNewPassword The confirmNewPassword to set.
	 */
	public void setConfirmNewPassword(final String confirmNewPassword) {
		this.confirmNewPassword = confirmNewPassword;
	}

}
