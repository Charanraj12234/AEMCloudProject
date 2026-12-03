
package com.adobe.aem.guides.demo.core.lifecycle;

import com.adobe.aem.guides.demo.core.services.LifecycleReferenceService;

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

@Component(
    service = LifecycleComponent.class,
    immediate = true
)
@Designate(ocd = LifecycleComponent.Config.class)
public class LifecycleComponent {

    private static final Logger LOG =
            LoggerFactory.getLogger(LifecycleComponent.class);

    @Reference
    private LifecycleReferenceService lifecycleReferenceService;

    @ObjectClassDefinition(
        name = "Demo OSGi Lifecycle Component",
        description = "Demonstrates OSGi component lifecycle methods"
    )
    public @interface Config {

        @AttributeDefinition(name = "Lifecycle Message")
        String lifecycle_message() default "Hello from AEM OSGi";
    }

    @Activate
    protected void activate(Config config) {
        LOG.info("LifecycleComponent ACTIVATED");
        LOG.info("Configured message: {}", config.lifecycle_message());

        LOG.info(
            "Referenced service says: {}",
            lifecycleReferenceService.getMessage()
        );
    }

    @Modified
    protected void modified(Config config) {
        LOG.info("LifecycleComponent CONFIGURATION MODIFIED");
        LOG.info("Updated message: {}", config.lifecycle_message());
    }

    @Deactivate
    protected void deactivate() {
        LOG.info("LifecycleComponent DEACTIVATED");
    }
}
