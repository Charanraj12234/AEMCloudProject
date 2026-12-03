
package com.adobe.aem.guides.demo.core.services;

import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component(service = LifecycleReferenceService.class, immediate = true)
public class LifecycleReferenceServiceImpl
        implements LifecycleReferenceService {

    private static final Logger LOG =
            LoggerFactory.getLogger(LifecycleReferenceServiceImpl.class);

    @Activate
    protected void activate() {
        LOG.info("LifecycleReferenceServiceImpl activated");
    }

    @Override
    public String getMessage() {
        return "Hello from the referenced OSGi service!";
    }
}
    