package com.adobe.aem.guides.demo.core.events;
import java.util.HashMap;
import java.util.Map;

import org.apache.sling.api.resource.ModifiableValueMap;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.event.Event;
import org.osgi.service.event.EventConstants;
import org.osgi.service.event.EventHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component(
    service = EventHandler.class,
    immediate = true,
    property = {
        EventConstants.EVENT_TOPIC + "=" + PagePublishEventHandler.REPLICATION_TOPIC
    }
)
public class PagePublishEventHandler implements EventHandler {

    private static final Logger LOG =
            LoggerFactory.getLogger(PagePublishEventHandler.class);

    static final String REPLICATION_TOPIC = "com/day/cq/replication";
    private static final String SUBSERVICE = "page-publish-event-service";

    @Reference
    private ResourceResolverFactory resolverFactory;

    @Override
    public void handleEvent(Event event) {

        String type = asString(event.getProperty("type"));
        if (!"activate".equalsIgnoreCase(type)) {
            return;
        }

        String userId = asString(event.getProperty("userId"));
        String[] paths = asStringArray(event.getProperty("paths"));
        if (paths.length == 0) {
            String single = asString(event.getProperty("path"));
            if (single != null) {
                paths = new String[] { single };
            }
        }

        Map<String, Object> auth = new HashMap<>();
        auth.put(ResourceResolverFactory.SUBSERVICE, SUBSERVICE);

        try (ResourceResolver rr = resolverFactory.getServiceResourceResolver(auth)) {

            for (String path : paths) {
                if (path == null
                        || !path.startsWith("/content/")
                        || path.startsWith("/content/dam/")) {
                    continue;
                }

                LOG.info("PAGE PUBLISHED. Path: {}, By: {}", path, userId);

                Resource content = rr.getResource(path + "/jcr:content");
                if (content == null) {
                    LOG.warn("No jcr:content under {}, skipping", path);
                    continue;
                }

                ModifiableValueMap props = content.adaptTo(ModifiableValueMap.class);
                if (props == null) {
                    LOG.error("Cannot modify {}. Check service user ACL", content.getPath());
                    continue;
                }

                props.put("changed", Boolean.TRUE);
                LOG.info("Set changed=true on {}", content.getPath());
            }

            if (rr.hasChanges()) {
                rr.commit();
            }

        } catch (Exception e) {
            LOG.error("Error handling publish event", e);
        }
    }

    private static String asString(Object o) {
        return o != null ? o.toString() : null;
    }

    private static String[] asStringArray(Object o) {
        if (o instanceof String[]) {
            return (String[]) o;
        }
        if (o instanceof String) {
            return new String[] { (String) o };
        }
        return new String[0];
    }
}