/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.services.domain.service.impl.progress;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledFuture;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.BatchStatus;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.securedatamanager.config.engine.commands.api.ConfigurationService;
import ch.post.it.evoting.securedatamanager.services.domain.model.config.VotingCardGenerationJobStatus;

@Service
public class VotingCardSetProgressManagerService {

	private static final Logger LOGGER = LoggerFactory.getLogger(VotingCardSetProgressManagerService.class);
	private final Map<String, VotingCardGenerationJobStatusProgressData> jobMap;
	private final ThreadPoolTaskScheduler taskScheduler;
	private final ConfigurationService configurationService;
	private boolean isCheckProgressTaskStopped = true;
	private ScheduledFuture<?> checkProgressTaskFuture;

	protected VotingCardSetProgressManagerService(final ConfigurationService configurationService) {
		this.configurationService = configurationService;
		this.taskScheduler = new ThreadPoolTaskScheduler();
		this.taskScheduler.setPoolSize(1);
		this.taskScheduler.afterPropertiesSet();
		this.jobMap = new ConcurrentHashMap<>();
	}

	public Future<VotingCardGenerationJobStatus> registerJob(final String jobId) {
		checkNotNull(jobId);

		LOGGER.info("Registered job. [jobId: {}]", jobId);

		// create a future that the client will 'wait' on, until we signal the job is complete
		final CompletableFuture<VotingCardGenerationJobStatus> future = new CompletableFuture<>();
		final VotingCardGenerationJobStatusProgressData votingCardGenerationJobStatusProgressData = new VotingCardGenerationJobStatusProgressData(
				future, new VotingCardGenerationJobStatus(jobId));
		jobMap.put(jobId, votingCardGenerationJobStatusProgressData);

		synchronized (this) {
			if (isCheckProgressTaskStopped) {
				LOGGER.debug("Starting 'check progress' task....");
				checkProgressTaskFuture = taskScheduler.scheduleWithFixedDelay(this::checkProgress, 2000);
				isCheckProgressTaskStopped = false;
			}

			return future;
		}
	}

	private void processJobStatus(final VotingCardGenerationJobStatus jobStatus) {
		final VotingCardGenerationJobStatusProgressData votingCardGenerationJobStatusProgressData = jobMap.get(jobStatus.getJobId());
		if (votingCardGenerationJobStatusProgressData == null) {
			LOGGER.warn(
					"Job not found in the 'job registry'. If this was a job you started it will not be updated correctly and you should restart it. [JobId: {}]",
					jobStatus.getJobId());
		} else {
			// update in-memory 'cache'
			votingCardGenerationJobStatusProgressData.setVotingCardGenerationJobStatus(jobStatus);
			// check if the job has completed
			if (BatchStatus.COMPLETED.equals(jobStatus.getStatus()) || BatchStatus.FAILED.equals(jobStatus.getStatus())) {
				// unblock future to update the job in the database
				votingCardGenerationJobStatusProgressData.getCompletableFuture().complete(jobStatus);
				jobMap.remove(jobStatus.getJobId());
				LOGGER.info("Signaled job completion. [jobId: {}, jobStatus: {}]", jobStatus.getJobId(), jobStatus.getStatus());
			}
		}
	}

	private void checkProgress() {
		final int registeredJobsCount = jobMap.size();
		if (registeredJobsCount == 0) {
			LOGGER.debug("No remaining jobs registered, stopping 'check progress' task....");
			checkProgressTaskFuture.cancel(false);
			isCheckProgressTaskStopped = true;
		}

		LOGGER.debug("Registered jobs remaining: {}", registeredJobsCount);

		configurationService.getJobs().stream()
				// from the complete list of jobs, keep the ones we know and that are not yet completed or failed
				.filter(job -> jobMap.containsKey(job.getJobId()))
				.filter(job -> !(BatchStatus.COMPLETED.equals(jobMap.get(job.getJobId()).getVotingCardGenerationJobStatus().getStatus())
						|| BatchStatus.FAILED.equals(jobMap.get(job.getJobId()).getVotingCardGenerationJobStatus().getStatus())))
				.forEach(this::processJobStatus);
	}

	private static class VotingCardGenerationJobStatusProgressData {
		private final CompletableFuture<VotingCardGenerationJobStatus> completableFuture;
		private VotingCardGenerationJobStatus votingCardGenerationJobStatus;

		VotingCardGenerationJobStatusProgressData(final CompletableFuture<VotingCardGenerationJobStatus> completableFuture,
				final VotingCardGenerationJobStatus votingCardGenerationJobStatus) {
			this.completableFuture = completableFuture;
			this.votingCardGenerationJobStatus = votingCardGenerationJobStatus;
		}

		public CompletableFuture<VotingCardGenerationJobStatus> getCompletableFuture() {
			return completableFuture;
		}

		public VotingCardGenerationJobStatus getVotingCardGenerationJobStatus() {
			return votingCardGenerationJobStatus;
		}

		public void setVotingCardGenerationJobStatus(final VotingCardGenerationJobStatus status) {
			this.votingCardGenerationJobStatus = status;
		}
	}
}


