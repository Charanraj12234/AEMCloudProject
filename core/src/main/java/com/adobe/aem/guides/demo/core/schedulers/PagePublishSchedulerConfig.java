package com.adobe.aem.guides.demo.core.schedulers;

import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@ObjectClassDefinition(
    name = "Demo Page Publish Scheduler Configuration",
    description = "Configuration for scheduled page publishing"
)
public @interface PagePublishSchedulerConfig {

    @AttributeDefinition(
        name = "Cron Expression",
        description = "Defines when the scheduler should execute"
    )
    String cronExpression() default "0 0/5 * * * ?";

    @AttributeDefinition(
        name = "Page Path",
        description = "Parent page path whose pages should be published"
    )
    String pagePath() default "/content/mydemo/us/en";

    @AttributeDefinition(
        name = "Scheduler Enabled",
        description = "Enable or disable the scheduler"
    )
    boolean schedulerEnabled() default true;
}