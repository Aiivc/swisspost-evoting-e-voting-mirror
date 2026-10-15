/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

@FunctionalInterface
public interface StreamOperation {
	void apply(InputStream inputStream, OutputStream outputStream) throws IOException;
}
