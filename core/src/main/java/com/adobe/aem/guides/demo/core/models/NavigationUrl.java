package com.adobe.aem.guides.demo.core.models;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

@Model(
    adaptables = Resource.class,
    defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class NavigationUrl {

    @ValueMapValue
    private String navigationName;

    @ValueMapValue
    private String navigationUrl;

    public String getNavigationName() {
        return navigationName;
    }

    public String getNavigationUrl() {
        return navigationUrl;
    }
}