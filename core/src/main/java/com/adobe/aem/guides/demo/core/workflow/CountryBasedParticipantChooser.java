package com.adobe.aem.guides.demo.core.workflow;

import org.osgi.service.component.annotations.Component;

import com.adobe.granite.workflow.WorkflowException;
import com.adobe.granite.workflow.WorkflowSession;
import com.adobe.granite.workflow.exec.WorkItem;
import com.adobe.granite.workflow.exec.ParticipantStepChooser;
import com.adobe.granite.workflow.metadata.MetaDataMap;

@Component(
    service = ParticipantStepChooser.class,
    property = {
        "chooser.label=Country Based Participant Chooser"
    }
)
public class CountryBasedParticipantChooser
        implements ParticipantStepChooser {

    @Override
    public String getParticipant(
            WorkItem workItem,
            WorkflowSession workflowSession,
            MetaDataMap args) throws WorkflowException {

        // Get the page path from workflow payload
        Object payload = workItem.getWorkflowData().getPayload();

        if (payload == null) {
            throw new WorkflowException(
                "Workflow payload is empty."
            );
        }

        String pagePath = payload.toString();

        // Assign US pages to US reviewer
        if (pagePath.startsWith("/content/demo/us/")) {
            return "us-reviewer";
        }

        // Assign India pages to India reviewer
        if (pagePath.startsWith("/content/demo/in/")) {
            return "in-reviewer";
        }

        // Handle unsupported page paths
        throw new WorkflowException(
            "No reviewer configured for page: " + pagePath
        );
    }
}
