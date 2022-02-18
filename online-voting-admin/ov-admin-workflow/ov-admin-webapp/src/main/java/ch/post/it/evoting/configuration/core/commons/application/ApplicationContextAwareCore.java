/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.application;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

/**
 * Wrapper to always return a reference to the Spring Application Context from within non-Spring enabled beans.
 */
public class ApplicationContextAwareCore implements ApplicationContextAware {

	/**
	 * The context.
	 */
	private static ApplicationContext CONTEXT;

	/**
	 * This is about the same as context.getBean("beanName"), except it has its own static handle to the Spring context, so calling this method
	 * statically will give access to the beans by name in the Spring application context. As in the context.getBean("beanName") call, the caller must
	 * cast to the appropriate target class. If the bean does not exist, then a Runtime error will be thrown.
	 *
	 * @param beanClass the bean class
	 * @return an Object reference to the named bean.
	 */
	public static Object getBean(final Class<?> beanClass) {
		return CONTEXT.getBean(beanClass);
	}

	/**
	 * Inits the context.
	 *
	 * @param context the context
	 */
	private static void initContext(final ApplicationContext context) {
		CONTEXT = context;
	}

	/**
	 * This method is called from within the ApplicationContext once it is done starting up, it will stick a reference to itself into this bean.
	 *
	 * @param context a reference to the ApplicationContext.
	 * @throws BeansException the beans exception
	 */
	@Override
	public void setApplicationContext(final ApplicationContext context) throws BeansException {
		initContext(context);
	}
}
