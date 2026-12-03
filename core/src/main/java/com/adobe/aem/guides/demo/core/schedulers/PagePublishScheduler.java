package com.adobe.aem.guides.demo.core.schedulers;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import javax.jcr.Session;

import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.apache.sling.commons.scheduler.Scheduler;
import org.apache.sling.commons.scheduler.ScheduleOptions;

import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.metatype.annotations.Designate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.day.cq.replication.ReplicationActionType;
import com.day.cq.replication.ReplicationException;
import com.day.cq.replication.Replicator;
import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageManager;

@Component(service = Runnable.class, immediate = true)
@Designate(ocd = PagePublishSchedulerConfig.class)
public class PagePublishScheduler implements Runnable {

    private static final Logger LOG = LoggerFactory.getLogger(PagePublishScheduler.class);

    private static final String SCHEDULER_NAME = "demo-page-publish-scheduler";

    private static final String SUBSERVICE_NAME = "page-publish-scheduler-service";

    @Reference
    private Scheduler scheduler;

    @Reference
    private ResourceResolverFactory resolverFactory;

    @Reference
    private Replicator replicator;

    private String cronExpression;
    private String pagePath;
    private boolean schedulerEnabled;

    @Activate
    @Modified
    protected void activate(PagePublishSchedulerConfig config) {

        cronExpression = config.cronExpression();
        pagePath = config.pagePath();
        schedulerEnabled = config.schedulerEnabled();

        LOG.info("Page Publish Scheduler configuration received");
        LOG.info("Cron Expression: {}", cronExpression);
        LOG.info("Page Path: {}", pagePath);
        LOG.info("Scheduler Enabled: {}", schedulerEnabled);

        scheduleTask();
    }

    private void scheduleTask() {

        // Remove previous scheduler registration
        scheduler.unschedule(SCHEDULER_NAME);

        if (!schedulerEnabled) {
            LOG.info("Page Publish Scheduler is disabled");
            return;
        }

        try {
            ScheduleOptions options = scheduler.EXPR(cronExpression);

            options.name(SCHEDULER_NAME);
            options.canRunConcurrently(false);

            boolean scheduled = scheduler.schedule(this, options);

            if (scheduled) {
                LOG.info(
                        "Page Publish Scheduler successfully registered");
            } else {
                LOG.error(
                        "Failed to register Page Publish Scheduler");
            }

        } catch (IllegalArgumentException e) {
            LOG.error(
                    "Invalid Cron Expression: {}",
                    cronExpression,
                    e);
        }
    }

    @Override
    public void run() {

        LOG.info("Page Publish Scheduler execution started");

        Map<String, Object> authInfo = new HashMap<>();
        authInfo.put(
                ResourceResolverFactory.SUBSERVICE,
                SUBSERVICE_NAME);

        try (ResourceResolver resolver = resolverFactory.getServiceResourceResolver(authInfo)) {

            PageManager pageManager = resolver.adaptTo(PageManager.class);

            Session session = resolver.adaptTo(Session.class);

            if (pageManager == null || session == null) {
                LOG.error("Unable to obtain PageManager or Session");
                return;
            }

            Page rootPage = pageManager.getPage(pagePath);

            if (rootPage == null) {
                LOG.error("Page not found at configured path: {}", pagePath);
                return;
            }

            // Publish the configured root page
            publishPage(session, rootPage.getPath());

            // Get all descendant pages recursively
            Iterator<Page> pages = rootPage.listChildren(null, true);

            while (pages.hasNext()) {

                Page page = pages.next();

                publishPage(session, page.getPath());
            }

            LOG.info(
                    "Page Publish Scheduler execution completed for: {}",
                    pagePath);

        } catch (LoginException e) {

            LOG.error(
                    "Unable to obtain service resource resolver",
                    e);

        }
    }

    private void publishPage(Session session, String path) {

        try {

            replicator.replicate(
                    session,
                    ReplicationActionType.ACTIVATE,
                    path);

            LOG.info("Successfully submitted page for publishing: {}", path);

        } catch (ReplicationException e) {

            LOG.error("Failed to publish page: {}", path, e);

        }
    }

    @Deactivate
    protected void deactivate() {

        scheduler.unschedule(SCHEDULER_NAME);

        LOG.info("Page Publish Scheduler stopped");
    }
}