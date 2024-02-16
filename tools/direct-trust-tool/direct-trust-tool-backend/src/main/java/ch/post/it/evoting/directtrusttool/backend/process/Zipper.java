/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.directtrusttool.backend.process;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class Zipper {

	private Zipper() {
		// utility class
	}

	public static byte[] zip(final Map<String, byte[]> filesMap) {
		try (final ByteArrayOutputStream baos = new ByteArrayOutputStream();
				final ZipOutputStream zos = new ZipOutputStream(baos)) {

			filesMap.forEach((key, value) -> writeFileEntry(zos, key, value));

			zos.close();
			baos.close();

			return baos.toByteArray();

		} catch (final IOException e) {
			throw new UncheckedIOException(e);
		}

	}

	private static void writeFileEntry(final ZipOutputStream zos, final String key, final byte[] value) {
		try {
			zos.putNextEntry(new ZipEntry(key));
			zos.write(value);
		} catch (final IOException e) {
			throw new UncheckedIOException(e);
		}
	}
}
