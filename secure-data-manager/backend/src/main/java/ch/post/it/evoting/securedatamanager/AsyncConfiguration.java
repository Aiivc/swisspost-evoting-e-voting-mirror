/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager;

import java.util.concurrent.Callable;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.aop.interceptor.SimpleAsyncUncaughtExceptionHandler;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.context.request.async.CallableProcessingInterceptor;
import org.springframework.web.context.request.async.TimeoutCallableProcessingInterceptor;
import org.springframework.web.servlet.config.annotation.AsyncSupportConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@EnableAsync
@Configuration
public class AsyncConfiguration implements AsyncConfigurer {

	private static final Logger LOGGER = LoggerFactory.getLogger(AsyncConfiguration.class);

	@Override
	@Bean("customAsyncExecutor")
	public AsyncTaskExecutor getAsyncExecutor() {
		final ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
		executor.setCorePoolSize(5);
		executor.setMaxPoolSize(10);
		executor.setQueueCapacity(25);

		return executor;
	}

	@Override
	public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
		return new SimpleAsyncUncaughtExceptionHandler();
	}

	@Bean
	public WebMvcConfigurer webMvcConfigurerConfigurer(
			@Value("${download.timeout}")
			final long downloadTimeout,
			@Qualifier("customAsyncExecutor")
			final AsyncTaskExecutor taskExecutor,
			final CallableProcessingInterceptor callableProcessingInterceptor) {

		return new WebMvcConfigurer() {
			@Override
			public void configureAsyncSupport(final AsyncSupportConfigurer configurer) {
				configurer.setDefaultTimeout(downloadTimeout).setTaskExecutor(taskExecutor);
				configurer.registerCallableInterceptors(callableProcessingInterceptor);
				WebMvcConfigurer.super.configureAsyncSupport(configurer);
			}
		};
	}

	@Bean
	public CallableProcessingInterceptor callableProcessingInterceptor(
			@Value("${download.timeout}")
			final long downloadTimeout) {

		return new TimeoutCallableProcessingInterceptor() {
			@Override
			public <T> Object handleTimeout(final NativeWebRequest request, final Callable<T> task) throws Exception {
				LOGGER.error("Timeout while performing request. [request: {}, timeout: {}]", request, downloadTimeout);
				return super.handleTimeout(request, task);
			}
		};
	}
}
