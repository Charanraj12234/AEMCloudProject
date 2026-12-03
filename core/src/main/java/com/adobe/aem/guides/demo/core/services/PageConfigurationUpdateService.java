package com.adobe.aem.guides.demo.core.services;

import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.PersistenceException;

public interface PageConfigurationUpdateService {

    void updateConfiguredPage()
            throws PersistenceException, LoginException;
}