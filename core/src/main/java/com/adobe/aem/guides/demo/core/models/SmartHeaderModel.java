package com.adobe.aem.guides.demo.core.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.annotation.PostConstruct;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ValueMap;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.ChildResource;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

@Model(
    adaptables = Resource.class,
    defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class SmartHeaderModel {

    @ValueMapValue
    private String headerText;

    @ValueMapValue
    private String headerPath;

    @ValueMapValue
    private boolean showDates;

    @ValueMapValue
    private boolean enableHeader;

    @ChildResource(name = "items")
    private Resource itemsResource;

    private List<NavigationItem> navigationItems;

    @PostConstruct
    protected void init() {
        List<NavigationItem> result = new ArrayList<>();

        if (itemsResource != null) {
            for (Resource child : itemsResource.getChildren()) {
                ValueMap properties = child.getValueMap();

                NavigationItem item = new NavigationItem(
                    properties.get("itemText", String.class),
                    properties.get("itemPath", String.class),
                    properties.get("itemDate", String.class)
                );

                result.add(item);
            }
        }

        navigationItems = Collections.unmodifiableList(result);
    }

    public String getHeaderText() {
        return headerText;
    }

    public String getHeaderPath() {
        return headerPath;
    }

    public boolean isShowDates() {
        return showDates;
    }

    public boolean isEnableHeader() {
        return enableHeader;
    }

    public List<NavigationItem> getNavigationItems() {
        return navigationItems == null
            ? Collections.emptyList()
            : navigationItems;
    }

    public static class NavigationItem {

        private final String itemText;
        private final String itemPath;
        private final String itemDate;

        public NavigationItem(
                String itemText,
                String itemPath,
                String itemDate) {
            this.itemText = itemText;
            this.itemPath = itemPath;
            this.itemDate = itemDate;
            //it is a constructor which is used to initialize the object of the class NavigationItem with the values provided as parameters. It assigns the values of itemText, itemPath, and itemDate to the corresponding instance variables of the class. 
        }

        public String getItemText() {
            return itemText;
        }

        public String getItemPath() {
            return itemPath;
        }

        public String getItemDate() {
            return itemDate;
        }
    }
}