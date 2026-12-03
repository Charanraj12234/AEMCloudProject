
package com.adobe.aem.guides.demo.core.jobs;

import java.util.HashMap;
import java.util.Map;

import javax.jcr.Session;

import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.apache.sling.api.resource.LoginException;

import org.apache.sling.event.jobs.Job;
import org.apache.sling.event.jobs.consumer.JobConsumer;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.day.cq.replication.Replicator;
import com.day.cq.replication.ReplicationActionType;
import com.day.cq.replication.ReplicationException;

@Component(
    service = JobConsumer.class,
    immediate = true,
    property = {
        JobConsumer.PROPERTY_TOPICS + "=demo/dam/asset/publish"
    }
)
public class DamAssetPublishJobConsumer implements JobConsumer {

    private static final Logger LOG =
            LoggerFactory.getLogger(DamAssetPublishJobConsumer.class);

    @Reference
    private Replicator replicator;

    @Reference
    private ResourceResolverFactory resolverFactory;

    @Override
    public JobResult process(Job job) {

        String assetPath = job.getProperty("assetPath", String.class);

        if (assetPath == null || !assetPath.startsWith("/content/dam/")) {
            LOG.error("Invalid asset path: {}", assetPath);
            return JobResult.FAILED;
        }

        Map<String, Object> authInfo = new HashMap<>();
        authInfo.put(
            ResourceResolverFactory.SUBSERVICE,
            "dam-publish-service"
        );

        try (ResourceResolver resolver =
                resolverFactory.getServiceResourceResolver(authInfo)) {

            Session session = resolver.adaptTo(Session.class);

            if (session == null) {
                LOG.error("Unable to get JCR session for asset: {}", assetPath);
                return JobResult.FAILED;
            }

            replicator.replicate(
                session,
                ReplicationActionType.ACTIVATE,
                assetPath
            );

            LOG.info("Asset published successfully: {}", assetPath);

            return JobResult.OK;

        } catch (LoginException | ReplicationException e) {

            LOG.error("Asset publishing failed: {}", assetPath, e);

            return JobResult.FAILED;
        }
    }
}
