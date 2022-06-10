/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.messagebrokerorchestrator;

import java.security.Security;
import java.util.SortedSet;

import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import com.google.common.collect.ImmutableSortedSet;

@SpringBootApplication(scanBasePackages = { "ch.post.it.evoting" })
@EnableJpaRepositories("ch.post.it.evoting")
@EntityScan("ch.post.it.evoting")
public class MessageBrokerOrchestratorApplication {

	public static final SortedSet<Integer> NODE_IDS = ImmutableSortedSet.of(1, 2, 3, 4);

	public static void main(String[] args) {
		Security.addProvider(new BouncyCastleProvider());
		SpringApplication.run(MessageBrokerOrchestratorApplication.class);
	}
}
