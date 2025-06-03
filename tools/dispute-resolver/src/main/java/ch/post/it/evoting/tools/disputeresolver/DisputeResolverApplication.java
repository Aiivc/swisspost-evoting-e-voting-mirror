/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.disputeresolver;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.ExitCodeGenerator;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import picocli.CommandLine;
import picocli.CommandLine.IFactory;

@SpringBootApplication
public class DisputeResolverApplication implements CommandLineRunner, ExitCodeGenerator {

	private final IFactory factory;
	private final ResolveCommand command;

	private int exitCode;

	public DisputeResolverApplication(
			final IFactory factory,
			final ResolveCommand command) {
		this.factory = factory;
		this.command = command;
	}

	public static void main(final String[] args) {
		System.exit(SpringApplication.exit(SpringApplication.run(DisputeResolverApplication.class, args)));
	}

	@Override
	public void run(final String... args) {
		exitCode = new CommandLine(command, factory).execute(args);
	}

	@Override
	public int getExitCode() {
		return exitCode;
	}

}
