package com.adobe.aem.guides.demo.core.models;

import java.util.List;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.ChildResource;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

@Model(
    adaptables = Resource.class,
    defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class CarouselModel {

    @ChildResource(name = "employees")
    private List<EmployeeItem> employees;

    @ValueMapValue
    private String accessibilityLabel;

    @ValueMapValue
    private boolean autoplay;

    @ValueMapValue
    private int autoplayDelay;

    @ValueMapValue
    private boolean pauseOnHover;

    @ValueMapValue
    private boolean pauseOnInteraction;

    public List<EmployeeItem> getEmployees() {
        return employees;
    }

    public String getAccessibilityLabel() {
        return accessibilityLabel;
    }

    public boolean isAutoplay() {
        return autoplay;
    }

    public int getAutoplayDelay() {
        return autoplayDelay > 0 ? autoplayDelay : 5000;
    }

    public boolean isPauseOnHover() {
        return pauseOnHover;
    }

    public boolean isPauseOnInteraction() {
        return pauseOnInteraction;
    }
}