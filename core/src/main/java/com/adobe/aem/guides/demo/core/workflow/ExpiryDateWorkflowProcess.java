package com.adobe.aem.guides.demo.core.workflow;

import java.util.Calendar;

import org.apache.sling.api.resource.ModifiableValueMap;
import org.apache.sling.api.resource.PersistenceException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.adobe.granite.workflow.WorkflowException;
import com.adobe.granite.workflow.WorkflowSession;
import com.adobe.granite.workflow.exec.WorkItem;
import com.adobe.granite.workflow.exec.WorkflowData;
import com.adobe.granite.workflow.exec.WorkflowProcess;
import com.adobe.granite.workflow.metadata.MetaDataMap;

@Component(
    service = WorkflowProcess.class,
    property = { "process.label=Demo - Set Expiry Date" }
)
@Designate(ocd = ExpiryDateWorkflowProcess.Config.class)
public class ExpiryDateWorkflowProcess implements WorkflowProcess {

    @ObjectClassDefinition(name = "Demo - Expiry Date Workflow Process")
    public @interface Config {

        @AttributeDefinition(name = "Template root",
                description = "Pages whose cq:template starts with this get the current date and time")
        String template_root() default "/conf/demo/";

        @AttributeDefinition(name = "Property name")
        String property_name() default "expiryDate";

        @AttributeDefinition(name = "Days back",
                description = "For all other templates, the date is this many days before now")
        int previous_days() default 1;
    }

    private static final Logger LOG = LoggerFactory.getLogger(ExpiryDateWorkflowProcess.class);

    private String templateRoot = "/conf/demo/";
    private String propertyName = "expiryDate";
    private int previousDays = 1;

    @Activate
    @Modified
    protected void activate(Config config) {
        this.templateRoot = config.template_root();
        this.propertyName = config.property_name();
        this.previousDays = config.previous_days();
    }

    @Override
    public void execute(WorkItem item, WorkflowSession wfSession, MetaDataMap args)
            throws WorkflowException {

        WorkflowData data = item.getWorkflowData();
        if (!"JCR_PATH".equals(data.getPayloadType())) {
            LOG.warn("Payload is not a JCR path, skipping");
            return;
        }

        String path = data.getPayload().toString();
        if (path.endsWith("/jcr:content")) {
            path = path.substring(0, path.length() - "/jcr:content".length());
        }

        ResourceResolver resolver = wfSession.adaptTo(ResourceResolver.class);
        if (resolver == null) {
            throw new WorkflowException("No resource resolver available from the workflow session");
        }

        Resource content = resolver.getResource(path + "/jcr:content");
        if (content == null) {
            LOG.warn("No jcr:content under {}, skipping", path);
            return;
        }

        ModifiableValueMap props = content.adaptTo(ModifiableValueMap.class);
        if (props == null) {
            throw new WorkflowException("Cannot modify " + content.getPath());
        }

        String template = props.get("cq:template", String.class);
        boolean belongsToProject = template != null && template.startsWith(templateRoot);

        Calendar value = Calendar.getInstance();
        if (!belongsToProject) {
            value.add(Calendar.DAY_OF_MONTH, -previousDays);
        }

        try {
            props.put(propertyName, value);
            resolver.commit();
        } catch (PersistenceException e) {
            resolver.revert();
            throw new WorkflowException("Could not save " + propertyName + " on " + content.getPath(), e);
        }

        LOG.info("Set {} = {} on {} (template: {}, belongs to project: {})",
                propertyName, value.getTime(), content.getPath(), template, belongsToProject);
    }
}