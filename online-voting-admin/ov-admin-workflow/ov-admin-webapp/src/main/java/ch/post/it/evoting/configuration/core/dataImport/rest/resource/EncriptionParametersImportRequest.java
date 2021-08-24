/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.rest.resource;

public class EncriptionParametersImportRequest {

	/**
	 * The p
	 */
	private String p;
	/**
	 * The q
	 */
	private String q;
	/**
	 * The g
	 */
	private String g;
	/**
	 * The seed
	 */
	private String seed;
	/**
	 * The pCounter
	 */
	private long pCounter;
	/**
	 * The qCounter
	 */
	private long qCounter;

	public String getP() {
		return p;
	}

	public void setP(String p) {
		this.p = p;
	}

	public String getQ() {
		return q;
	}

	public void setQ(String q) {
		this.q = q;
	}

	public String getG() {
		return g;
	}

	public void setG(String g) {
		this.g = g;
	}

	public String getSeed() {
		return seed;
	}

	public void setSeed(String seed) {
		this.seed = seed;
	}

	public long getpCounter() {
		return pCounter;
	}

	public void setpCounter(long pCounter) {
		this.pCounter = pCounter;
	}

	public long getqCounter() {
		return qCounter;
	}

	public void setqCounter(long qCounter) {
		this.qCounter = qCounter;
	}
}
