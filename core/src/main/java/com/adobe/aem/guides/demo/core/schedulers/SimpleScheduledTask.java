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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component(
    service = Runnable.class,
    immediate = true
)
@Designate(ocd = SimpleScheduledTask.Config.class)
public class SimpleScheduledTask implements Runnable {

    private static final Logger LOG =
            LoggerFactory.getLogger(SimpleScheduledTask.class);

    private static final String SCHEDULER_NAME =
            "demo-simple-scheduled-task";

    @Reference
    private Scheduler scheduler;

    @ObjectClassDefinition(
        name = "Demo Simple Scheduled Task",
        description = "Runs a scheduled task at a configurable interval"
    )
    public @interface Config {

        @AttributeDefinition(name = "Cron-job expression")
        String scheduler_expression() default "0/30 * * * * ?";

        @AttributeDefinition(name = "Concurrent task")
        boolean scheduler_concurrent() default false;

        @AttributeDefinition(name = "Task parameter")
        String myParameter() default "AEM Cloud Scheduler";
    }

    private String myParameter;
    private String cronExpression;
    private boolean concurrent;

    @Activate
    protected void activate(Config config) {
        configure(config);
        LOG.info("SimpleScheduledTask activated");
    }

    @Modified
    protected void modified(Config config) {
        configure(config);
        LOG.info("SimpleScheduledTask configuration modified");
    }

    private void configure(Config config) {
        myParameter = config.myParameter();
        cronExpression = config.scheduler_expression();
        concurrent = config.scheduler_concurrent();

        scheduler.unschedule(SCHEDULER_NAME);

        ScheduleOptions options = scheduler.EXPR(cronExpression);
        options.name(SCHEDULER_NAME);
        options.canRunConcurrently(concurrent);

        boolean scheduled = scheduler.schedule(this, options);

        LOG.info(
            "Scheduler registration result: {}, cron: {}",
            scheduled,
            cronExpression
        );
    }

    @Override
    public void run() {
        LOG.info("SimpleScheduledTask is running. Parameter: {}",
                myParameter);
    }

    @Deactivate
    protected void deactivate() {
        scheduler.unschedule(SCHEDULER_NAME);
        LOG.info("SimpleScheduledTask deactivated");
    }
}
