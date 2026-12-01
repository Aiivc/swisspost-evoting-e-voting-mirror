/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ExitCodeGenerator;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;

@SpringBootApplication
public class FileCryptorApplication implements ExitCodeGenerator {

	private final EncryptionDecryptionService encryptionDecryptionService;
	private int exitCode;

	static void main(final String[] args) {
		System.exit(SpringApplication.exit(SpringApplication.run(FileCryptorApplication.class)));
	}

	public FileCryptorApplication(final EncryptionDecryptionService encryptionDecryptionService) {
		this.encryptionDecryptionService = encryptionDecryptionService;
	}

	@EventListener(ApplicationReadyEvent.class)
	public void onApplicationReadyEvent() {
		try {
			encryptionDecryptionService.run();
			exitCode = 0;
		} catch (final RuntimeException e) {
			exitCode = 1;
		}
	}

	@Override
	public int getExitCode() {
		return exitCode;
	}

}
