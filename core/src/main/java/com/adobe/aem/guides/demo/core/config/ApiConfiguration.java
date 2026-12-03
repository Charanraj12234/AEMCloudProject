package com.adobe.aem.guides.demo.core.config;

import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@ObjectClassDefinition(
    name = "My Demo API Configuration",
    description = "Configuration for API details and AEM page path"
)
public @interface ApiConfiguration {

    @AttributeDefinition(
        name = "Client ID",
        description = "Client ID used for the API integration"
    )
    String clientId();

    @AttributeDefinition(
        name = "API Token",
        description = "API authentication token"
    )
    String apiToken();

    @AttributeDefinition(
        name = "Page Path",
        description = "AEM page path where API details will be stored"
    )
    String pagePath();
}

