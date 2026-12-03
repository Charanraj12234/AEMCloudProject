package com.adobe.aem.guides.demo.core.services.impl;

import java.util.Collections;
import java.util.Map;

import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.ModifiableValueMap;
import org.apache.sling.api.resource.PersistenceException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.adobe.aem.guides.demo.core.services.ApiConfigurationService;
import com.adobe.aem.guides.demo.core.services.PageConfigurationUpdateService;

import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageManager;

@Component(service = PageConfigurationUpdateService.class)
public class PageConfigurationUpdateServiceImpl
        implements PageConfigurationUpdateService {

    private static final Logger LOG =
            LoggerFactory.getLogger(PageConfigurationUpdateServiceImpl.class);

    private static final String SUBSERVICE =
            "api-configuration-service";

    @Reference
    private ApiConfigurationService apiConfigurationService;

    @Reference
    private ResourceResolverFactory resourceResolverFactory;

    @Override
    public void updateConfiguredPage()
            throws PersistenceException, LoginException {

        String pagePath = apiConfigurationService.getPagePath();
        String clientId = apiConfigurationService.getClientId();
        String apiToken = apiConfigurationService.getApiToken();

        if (pagePath == null || pagePath.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Configured page path is empty.");
        }

        if (clientId == null || clientId.trim().isEmpty()
                || apiToken == null || apiToken.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Client ID or API Token is not configured.");
        }

        Map<String, Object> authInfo = Collections.singletonMap(
                ResourceResolverFactory.SUBSERVICE, SUBSERVICE);

        try (ResourceResolver resolver =
                resourceResolverFactory.getServiceResourceResolver(authInfo)) {

            PageManager pageManager = resolver.adaptTo(PageManager.class);

            if (pageManager == null) {
                throw new IllegalStateException(
                        "Unable to obtain AEM PageManager.");
            }

            Page page = pageManager.getPage(pagePath);

            if (page == null) {
                throw new IllegalArgumentException(
                        "Invalid AEM page path: " + pagePath);
            }

            Resource contentResource =
                    resolver.getResource(pagePath + "/jcr:content");

            if (contentResource == null) {
                throw new IllegalArgumentException(
                        "Page jcr:content does not exist: " + pagePath);
            }

            ModifiableValueMap properties =
                    contentResource.adaptTo(ModifiableValueMap.class);

            if (properties == null) {
                throw new IllegalStateException(
                        "Unable to modify page properties.");
            }

            properties.put("clientId", clientId);
            properties.put("apiToken", apiToken);

            resolver.commit();

            LOG.info(
                    "API configuration properties updated for page: {}",
                    pagePath);
        }
    }
}