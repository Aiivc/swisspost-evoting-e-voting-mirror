/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.xmlsignature;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ExitCodeGenerator;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;

@SpringBootApplication
public class XmlSignatureApplication implements ExitCodeGenerator {

	private final XmlSignatureCommandLine xmlSignatureCommandLine;
	private final ApplicationArguments applicationArguments;
	private int exitCode;

	public XmlSignatureApplication(
			final XmlSignatureCommandLine xmlSignatureCommandLine,
			final ApplicationArguments applicationArguments) {
		this.xmlSignatureCommandLine = xmlSignatureCommandLine;
		this.applicationArguments = applicationArguments;
	}

	@EventListener(ApplicationReadyEvent.class)
	public void onApplicationReadyEvent() {
		exitCode = xmlSignatureCommandLine.run(applicationArguments.getSourceArgs());
	}

	@Override
	public int getExitCode() {
		return exitCode;
	}

	static void main(final String[] args) {
		System.exit(SpringApplication.exit(SpringApplication.run(XmlSignatureApplication.class, args)));
	}
}
