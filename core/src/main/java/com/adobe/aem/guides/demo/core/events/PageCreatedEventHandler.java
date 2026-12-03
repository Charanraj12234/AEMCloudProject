
package com.adobe.aem.guides.demo.core.events;

import java.util.Collections;
import java.util.Iterator;
import java.util.Map;


import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.event.Event;
import org.osgi.service.event.EventConstants;
import org.osgi.service.event.EventHandler;

import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.adobe.granite.workflow.model.WorkflowModel;
import com.adobe.granite.workflow.WorkflowException;
import com.adobe.granite.workflow.exec.WorkflowData;
import com.adobe.granite.workflow.WorkflowSession;

import com.day.cq.wcm.api.PageEvent;
import com.day.cq.wcm.api.PageModification;

@Component(
    service = EventHandler.class,
    property = {
        EventConstants.EVENT_TOPIC + "=" + PageEvent.EVENT_TOPIC
    }
)
public class PageCreatedEventHandler implements EventHandler {

    private static final Logger LOG =
            LoggerFactory.getLogger(PageCreatedEventHandler.class);

    private static final String SUBSERVICE =
            "page-created-workflow-service";

    private static final String WORKFLOW_MODEL =
            "/var/workflow/models/country-based-review-workflow";

    @Reference
    private ResourceResolverFactory resourceResolverFactory;

    @Override
    public void handleEvent(Event event) {

        PageEvent pageEvent = PageEvent.fromEvent(event);

        if (pageEvent == null) {
            return;
        }

        Iterator<PageModification> modifications =
                pageEvent.getModifications();

        while (modifications.hasNext()) {

            PageModification modification = modifications.next();

            if (modification.getType()
                    != PageModification.ModificationType.CREATED) {
                continue;
            }

            String pagePath = modification.getPath();

            // Only process the US and India paths supported
            // by our current CountryBasedParticipantChooser.
            if (pagePath == null
                    || !(pagePath.startsWith("/content/demo/us/")
                    || pagePath.startsWith("/content/demo/in/"))) {
                continue;
            }

            startWorkflow(pagePath);
        }
    }

    private void startWorkflow(String pagePath) {

        Map<String, Object> authInfo =
                Collections.singletonMap(
                        ResourceResolverFactory.SUBSERVICE,
                        SUBSERVICE
                );

        try (ResourceResolver resourceResolver =
                     resourceResolverFactory.getServiceResourceResolver(authInfo)) {

            WorkflowSession workflowSession =
                    resourceResolver.adaptTo(WorkflowSession.class);

            if (workflowSession == null) {
                LOG.error("Could not obtain WorkflowSession for page: {}",
                        pagePath);
                return;
            }

            WorkflowModel workflowModel =
                    workflowSession.getModel(WORKFLOW_MODEL);

            if (workflowModel == null) {
                LOG.error("Workflow model not found: {}", WORKFLOW_MODEL);
                return;
            }

            WorkflowData workflowData =
                    workflowSession.newWorkflowData("JCR_PATH", pagePath);

            workflowSession.startWorkflow(workflowModel, workflowData);

            LOG.info("Workflow started successfully for page: {}", pagePath);

        } catch (LoginException | WorkflowException e) {

            LOG.error("Unable to start workflow for page: {}", pagePath, e);
        }
    }
}
