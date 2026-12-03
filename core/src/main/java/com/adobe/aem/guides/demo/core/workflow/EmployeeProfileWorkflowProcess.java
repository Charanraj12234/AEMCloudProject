
package com.adobe.aem.guides.demo.core.workflow;

import org.osgi.service.component.annotations.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.adobe.granite.workflow.WorkflowException;
import com.adobe.granite.workflow.exec.WorkItem;
import com.adobe.granite.workflow.exec.WorkflowProcess;
import com.adobe.granite.workflow.WorkflowSession;
import com.adobe.granite.workflow.metadata.MetaDataMap;

@Component(
    service = WorkflowProcess.class,
    property = {
        "process.label=Employee Profile Logging Process"
    }
)
public class EmployeeProfileWorkflowProcess implements WorkflowProcess {

    private static final Logger LOG =
            LoggerFactory.getLogger(EmployeeProfileWorkflowProcess.class);

    @Override
    public void execute(
            WorkItem workItem,
            WorkflowSession workflowSession,
            MetaDataMap args) throws WorkflowException {

        Object payload = workItem.getWorkflowData().getPayload();

        LOG.info("Employee Profile workflow process started.");

        LOG.info("Workflow payload: {}", payload);

        LOG.info("Employee Profile workflow process completed.");
    }
}
