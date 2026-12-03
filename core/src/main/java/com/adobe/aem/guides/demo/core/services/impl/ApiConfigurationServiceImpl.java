package com.adobe.aem.guides.demo.core.services.impl;

import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.metatype.annotations.Designate;

import com.adobe.aem.guides.demo.core.config.ApiConfiguration;
import com.adobe.aem.guides.demo.core.services.ApiConfigurationService;

@Component(
    service = ApiConfigurationService.class,
    immediate = true
)
@Designate(ocd = ApiConfiguration.class)
public class ApiConfigurationServiceImpl
        implements ApiConfigurationService {

    private String clientId;
    private String apiToken;
    private String pagePath;

    @Activate
    @Modified
    protected void activate(ApiConfiguration config) {

        clientId = config.clientId();
        apiToken = config.apiToken();
        pagePath = config.pagePath();
    }

    @Override
    public String getClientId() {
        return clientId;
    }

    @Override
    public String getApiToken() {
        return apiToken;
    }

    @Override
    public String getPagePath() {
        return pagePath;
    }
}
