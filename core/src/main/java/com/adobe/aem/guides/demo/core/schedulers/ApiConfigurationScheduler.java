package com.adobe.aem.guides.demo.core.schedulers;

import org.apache.sling.commons.scheduler.ScheduleOptions;
import org.apache.sling.commons.scheduler.Scheduler;

import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.component.annotations.Reference;

import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.PersistenceException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.adobe.aem.guides.demo.core.services.PageConfigurationUpdateService;

@Component(
    service = Runnable.class,
    immediate = true
)
@Designate(ocd = ApiConfigurationScheduler.Config.class)
public class ApiConfigurationScheduler implements Runnable {

    private static final Logger LOG =
            LoggerFactory.getLogger(ApiConfigurationScheduler.class);

    private static final String JOB_NAME =
            "api-configuration-scheduler";

    @ObjectClassDefinition(
        name = "My Demo API Configuration Scheduler",
        description = "Schedules API configuration updates"
    )
    public @interface Config {

        @AttributeDefinition(
            name = "Cron Expression",
            description = "Cron expression controlling scheduler execution"
        )
        String cronExpression() default "0 */5 * * * ?";
    }

    @Reference
    private Scheduler scheduler;

    @Reference
    private PageConfigurationUpdateService updateService;

    @Activate
    @Modified
    protected void activate(Config config) {

        scheduler.unschedule(JOB_NAME);

        String cronExpression = config.cronExpression();

        if (cronExpression == null || cronExpression.trim().isEmpty()) {
            LOG.error("Cron expression is empty. Scheduler not registered.");
            return;
        }

        ScheduleOptions options = scheduler.EXPR(cronExpression);

        options.name(JOB_NAME);
        options.canRunConcurrently(false);

        boolean scheduled = scheduler.schedule(this, options);

        if (scheduled) {
            LOG.info("API Configuration Scheduler registered with cron: {}",
                    cronExpression);
        } else {
            LOG.error("Unable to register API Configuration Scheduler.");
        }
    }

    @Deactivate
    protected void deactivate() {
        scheduler.unschedule(JOB_NAME);
        LOG.info("API Configuration Scheduler stopped.");
    }

    @Override
    public void run() {

        LOG.info("API Configuration Scheduler execution started.");

        try {
            updateService.updateConfiguredPage();

            LOG.info("API Configuration Scheduler execution completed.");

        } catch (LoginException | PersistenceException e) {
            LOG.error("Unable to update configured page properties.", e);

        } catch (Exception e) {
            LOG.error("Unexpected scheduler execution error.", e);
        }
    }
}