package com.adobe.aem.guides.demo.core.models;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Exporter;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.Self;

import com.adobe.cq.export.json.ComponentExporter;
import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageManager;

@Model(
    adaptables = SlingHttpServletRequest.class,
    adapters = {PagePaginationModel.class, ComponentExporter.class},
    resourceType = "demo/components/pagepagination",
    defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
@Exporter(name = "jackson", extensions = "json")
public class PagePaginationModel implements ComponentExporter {

    @Self
    private SlingHttpServletRequest request;

    private List<String> pages = new ArrayList<>();

    private int totalItems;
    private int pageLimit;
    private int pageSize;

    @PostConstruct
    protected void init() {

        pageLimit = getParameter("pageLimit", 10);
        pageSize = getParameter("pageSize", 1);

        Resource resource = request.getResource();
        ResourceResolver resolver = resource.getResourceResolver();

        String pagePath = resource.getValueMap().get("pagePath", String.class);

        PageManager pageManager = resolver.adaptTo(PageManager.class);
        Page parentPage = pageManager != null && pagePath != null
                ? pageManager.getPage(pagePath) : null;

        if (parentPage == null) {
            return;
        }

        List<String> allPages = new ArrayList<>();
        allPages.add(parentPage.getPath());

        Iterator<Page> children = parentPage.listChildren();

        while (children.hasNext()) {
            allPages.add(children.next().getPath());
        }

        totalItems = allPages.size();

        long startIndex = (long) (pageSize - 1) * pageLimit;

        if (startIndex < totalItems) {
            int start = (int) startIndex;
            int end = Math.min(start + pageLimit, totalItems);
            pages = new ArrayList<>(allPages.subList(start, end));
        }
    }

    private int getParameter(String name, int defaultValue) {

        Map<String, String[]> parameters = request.getParameterMap();
        String[] values = parameters.get(name);

        if (values == null || values.length == 0) {
            return defaultValue;
        }

        try {
            int value = Integer.parseInt(values[0].trim());
            return value > 0 ? value : defaultValue;
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public List<String> getPages() {
        return pages;
    }

    public int getTotalItems() {
        return totalItems;
    }

    public int getPageLimit() {
        return pageLimit;
    }

    public int getPageSize() {
        return pageSize;
    }

    @Override
    public String getExportedType() {
        return request.getResource().getResourceType();
    }
}
