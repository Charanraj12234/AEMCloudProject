package com.adobe.aem.guides.demo.core.schedulers;

import java.util.Calendar;
import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import javax.jcr.Session;
import javax.jcr.query.Query;

import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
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

import com.day.cq.replication.ReplicationActionType;
import com.day.cq.replication.ReplicationException;
import com.day.cq.replication.ReplicationStatus;
import com.day.cq.replication.Replicator;

@Component(service = Runnable.class, immediate = true)
@Designate(ocd = ExpiryPageScheduler.Config.class)
public class ExpiryPageScheduler implements Runnable {

    private static final Logger LOG = LoggerFactory.getLogger(ExpiryPageScheduler.class);
    private static final String JOB_NAME = "demo-expiry-page-scheduler";
    private static final String SUBSERVICE = "expiry-scheduler";

    @ObjectClassDefinition(name = "Demo - Expiry Page Scheduler")
    public @interface Config {

        // CHANGE A: key renamed from scheduler_expression so Sling does not schedule this job a second time
        @AttributeDefinition(name = "Cron expression (Quartz, 6 fields)")
        String cron_expression() default "0 0/3 * * * ?";

        @AttributeDefinition(name = "Content root")
        String content_root() default "/content";

        @AttributeDefinition(name = "Current window (minutes)")
        int window_minutes() default 5;

        @AttributeDefinition(name = "Enabled")
        boolean enabled() default true;
    }

    @Reference
    private Scheduler scheduler;

    @Reference
    private ResourceResolverFactory resolverFactory;

    @Reference
    private Replicator replicator;

    private volatile Config config;

    @Activate
    @Modified
    protected void activate(Config config) {
        this.config = config;
        scheduler.unschedule(JOB_NAME);
        if (!config.enabled()) {
            LOG.info("Expiry scheduler disabled");
            return;
        }
        try {
            ScheduleOptions options = scheduler.EXPR(config.cron_expression());
            options.name(JOB_NAME);
            options.canRunConcurrently(false);
            scheduler.schedule(this, options);
            LOG.info("Expiry scheduler scheduled with '{}'", config.cron_expression());
        } catch (Exception e) {
            LOG.error("Could not schedule with expression '{}'", config.cron_expression(), e);
        }
    }

    @Deactivate
    protected void deactivate() {
        scheduler.unschedule(JOB_NAME);
    }

    @Override
    public void run() {
        LOG.info("Expiry run started");
        Map<String, Object> auth = Collections.singletonMap(ResourceResolverFactory.SUBSERVICE, SUBSERVICE);
        try (ResourceResolver resolver = resolverFactory.getServiceResourceResolver(auth)) {
            Session session = resolver.adaptTo(Session.class);
            long windowStart = System.currentTimeMillis()
                    - TimeUnit.MINUTES.toMillis(config.window_minutes());

            String root = config.content_root().replace("'", "''");
            String sql = "SELECT * FROM [cq:PageContent] AS s WHERE ISDESCENDANTNODE(s, '" + root
                    + "') AND s.[expiryDate] IS NOT NULL";

            int published = 0;
            int unpublished = 0;
            int skipped = 0;
            int failed = 0;
            int found = 0;

            Iterator<Resource> it = resolver.findResources(sql, Query.JCR_SQL2);
            while (it.hasNext()) {
                Resource content = it.next();
                Resource page = content.getParent();
                if (page == null) {
                    continue;
                }
                found++;
                String path = page.getPath();
                try {
                    Calendar expiry = content.getValueMap().get("expiryDate", Calendar.class);
                    if (expiry == null) {
                        LOG.warn("SKIP {} : expiryDate is missing or not a Date type", path);
                        skipped++;
                        continue;
                    }

                    ReplicationStatus status = page.adaptTo(ReplicationStatus.class);
                    boolean activated = status != null && status.isActivated();

                    // CHANGE B: every decision is logged
                    if (expiry.getTimeInMillis() >= windowStart) {
                        if (activated) {
                            LOG.info("SKIP {} : expiryDate is current, already published", path);
                            skipped++;
                            continue;
                        }
                        replicator.replicate(session, ReplicationActionType.ACTIVATE, path);
                        LOG.info("QUEUED PUBLISH {} (expiryDate={})", path, expiry.getTime());
                        published++;
                    } else {
                        if (!activated) {
                            LOG.info("SKIP {} : expiryDate is previous, but page is not published", path);
                            skipped++;
                            continue;
                        }
                        replicator.replicate(session, ReplicationActionType.DEACTIVATE, path);
                        LOG.info("QUEUED UNPUBLISH {} (expiryDate={})", path, expiry.getTime());
                        unpublished++;
                    }
                } catch (ReplicationException e) {
                    failed++;
                    LOG.error("Replication failed for {}", path, e);
                } catch (Exception e) {
                    failed++;
                    LOG.error("Unexpected error for {}", path, e);
                }
            }
            LOG.info("Expiry run done: found={}, published={}, unpublished={}, skipped={}, failed={}",
                    found, published, unpublished, skipped, failed);
        } catch (LoginException e) {
            LOG.error("Cannot get service resource resolver for subservice '{}'. Check service user mapping.",
                    SUBSERVICE, e);
        } catch (Exception e) {
            LOG.error("Expiry scheduler run failed", e);
        }
    }
}