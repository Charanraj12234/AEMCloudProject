package com.adobe.aem.guides.demo.core.listeners;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.event.Event;
import org.osgi.service.event.EventConstants;
import org.osgi.service.event.EventHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.day.cq.replication.ReplicationAction;
import com.day.cq.replication.ReplicationActionType;

@Component(service = EventHandler.class, immediate = true,
        property = { EventConstants.EVENT_TOPIC + "=" + ReplicationAction.EVENT_TOPIC })
public class PagePublishLogListener implements EventHandler {

    private static final Logger LOG = LoggerFactory.getLogger(PagePublishLogListener.class);

    @Override
    public void handleEvent(Event event) {
        try {
            ReplicationAction action = ReplicationAction.fromEvent(event);
            if (action == null) { return; }
            String path = action.getPath();
            if (path == null || !path.startsWith("/content/") || path.startsWith("/content/dam/")) { return; }

            ReplicationActionType type = action.getType();
            if (type == ReplicationActionType.ACTIVATE) {
                LOG.info("PAGE PUBLISHED   : {} (by {})", path, action.getUserId());
            } else if (type == ReplicationActionType.DEACTIVATE) {
                LOG.info("PAGE UNPUBLISHED : {} (by {})", path, action.getUserId());
            }
        } catch (Exception e) {
            LOG.error("Failed to log replication event", e);
        }
    }
}
