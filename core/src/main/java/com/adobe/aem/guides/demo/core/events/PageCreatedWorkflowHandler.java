package com.adobe.aem.guides.demo.core.events;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.event.Event;
import org.osgi.service.event.EventConstants;
import org.osgi.service.event.EventHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.adobe.granite.workflow.WorkflowSession;
import com.adobe.granite.workflow.exec.WorkflowData;
import com.adobe.granite.workflow.model.WorkflowModel;
import com.day.cq.wcm.api.PageEvent;
import com.day.cq.wcm.api.PageModification;

@Component(
    service = EventHandler.class,
    immediate = true,
    property = {
        EventConstants.EVENT_TOPIC + "=" + PageCreatedWorkflowHandler.PAGE_TOPIC
    }
)
public class PageCreatedWorkflowHandler implements EventHandler {

    private static final Logger LOG = LoggerFactory.getLogger(PageCreatedWorkflowHandler.class);

    // Same value as PageEvent.EVENT_TOPIC
    static final String PAGE_TOPIC = "com/day/cq/wcm/core/page";

    private static final String SUBSERVICE = "expiry-event-service";
    private static final String MODEL_ID = "/var/workflow/models/expiry-date-workflow";

    @Reference
    private ResourceResolverFactory resolverFactory;

    @Override
    public void handleEvent(Event event) {

        PageEvent pageEvent = PageEvent.fromEvent(event);
        if (pageEvent == null) {
            return;
        }

        List<String> createdPages = new ArrayList<>();
        Iterator<PageModification> modifications = pageEvent.getModifications();
        while (modifications.hasNext()) {
            PageModification modification = modifications.next();
            String path = modification.getPath();
            if (modification.getType() == PageModification.ModificationType.CREATED
                    && path != null
                    && path.startsWith("/content/")
                    && !path.startsWith("/content/dam/")) {
                createdPages.add(path);
            }
        }

        if (createdPages.isEmpty()) {
            return;
        }

        Map<String, Object> auth = new HashMap<>();
        auth.put(ResourceResolverFactory.SUBSERVICE, SUBSERVICE);

        try (ResourceResolver rr = resolverFactory.getServiceResourceResolver(auth)) {

            WorkflowSession wfSession = rr.adaptTo(WorkflowSession.class);
            if (wfSession == null) {
                LOG.error("Could not get a workflow session. Check the service user mapping and ACL");
                return;
            }

            WorkflowModel model = wfSession.getModel(MODEL_ID);

            for (String path : createdPages) {
                LOG.info("Page created: {}", path);
                WorkflowData data = wfSession.newWorkflowData("JCR_PATH", path);
                wfSession.startWorkflow(model, data);
                LOG.info("Started workflow {} for {}", MODEL_ID, path);
            }

        } catch (Exception e) {
            LOG.error("Could not start the expiry date workflow", e);
        }
    }
}
