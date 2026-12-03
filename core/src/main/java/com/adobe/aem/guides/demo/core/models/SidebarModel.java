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
public class SidebarModel {

    // Header tab properties
    @ValueMapValue
    private String logoPath;

    @ValueMapValue
    private String logoMobileImage;

    @ValueMapValue
    private String logoLink;

    @ValueMapValue
    private String enableHeader;

    // Header Links composite multifield
    @ChildResource(name = "headerLinks")
    private List<HeaderLink> headerLinks;

    // Sidebar Navigation nested composite multifield
    @ChildResource(name = "sidebarNavigation")
    private List<SidebarNavigationItem> sidebarNavigation;

    // Region tab property
    @ValueMapValue
    private String country;

    public String getLogoPath() {
        return logoPath;
    }

    public String getLogoMobileImage() {
        return logoMobileImage;
    }

    public String getLogoLink() {
        return logoLink;
    }

    public boolean isHeaderEnabled() {
        return Boolean.parseBoolean(enableHeader);
    }

    public List<HeaderLink> getHeaderLinks() {
        return headerLinks;
    }

    public List<SidebarNavigationItem> getSidebarNavigation() {
        return sidebarNavigation;
    }

    public String getCountry() {
        return country;
    }
}