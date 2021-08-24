/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCard.service.impl;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.util.Map;
import java.util.Map.Entry;

import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

@SuppressWarnings("restriction")
public class TestHttpServer {

	private static int setPorts() throws IOException {
		return discoverFreePorts(8080, 8180);
	}

	private static int discoverFreePorts(int from, int to) throws IOException {
		int result = 0;
		ServerSocket tempServer = null;

		for (int i = from; i <= to; i++) {
			try {
				tempServer = new ServerSocket(i);
				result = tempServer.getLocalPort();
				break;

			} catch (IOException ex) {
				continue; // try next port
			}
		}

		if (result == 0) {
			throw new IOException("no free port found");
		}

		tempServer.close();
		return result;
	}

	public static int setupHttpServer(Map<String, HttpHandler> httpHandlers) {
		try {

			int port = setPorts();

			// setup the socket address
			InetSocketAddress address = new InetSocketAddress(port);

			// initialise the HTTP server
			HttpServer httpServer = HttpServer.create(address, 0);
			for (Entry<String, HttpHandler> httpContext : httpHandlers.entrySet()) {
				httpServer.createContext(httpContext.getKey(), httpContext.getValue());
			}

			httpServer.setExecutor(null); // creates a default executor
			httpServer.start();
			return port;

		} catch (Exception exception) {
			System.out.println("Failed to create HTTP server on port 8080 of localhost");
			throw new RuntimeException(exception);

		}
	}

}
