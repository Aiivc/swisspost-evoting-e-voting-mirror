/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.disputeresolver;

import java.io.IOException;
import java.nio.file.LinkOption;
import java.nio.file.Path;

import org.springframework.stereotype.Component;

import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Component
@Command(description = "Download the generated keystores.",
		mixinStandardHelpOptions = true,
		versionProvider = ResolveCommand.ManifestVersionProvider.class)
public class ResolveCommand implements Runnable {

	private final DisputeResolverService disputeResolverService;

	private Path inputPath;

	public ResolveCommand(
			final DisputeResolverService disputeResolverService) {
		this.disputeResolverService = disputeResolverService;
	}

	@Option(names = { "--input" },
			description = "The path to directory containing the votes.",
			required = true)
	private void setInputPath(final Path inputPath) {
		try {
			this.inputPath = inputPath.toRealPath(LinkOption.NOFOLLOW_LINKS);
		} catch (final IOException e) {
			throw new IllegalStateException(String.format("The provided directory path does not exist. [path: %s]", inputPath));
		}
	}

	@Override
	public void run() {
		disputeResolverService.resolve(inputPath);
	}

	static class ManifestVersionProvider implements CommandLine.IVersionProvider {
		public String[] getVersion() {
			final String version = getClass().getPackage().getImplementationVersion();
			return new String[] { "Dispute Resolver " + version };
		}
	}

}


