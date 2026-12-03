package com.adobe.aem.guides.demo.core.servlets;

import java.io.IOException;

import javax.servlet.Servlet;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.PersistenceException;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.adobe.aem.guides.demo.core.services.PageConfigurationUpdateService;

@Component(
    service = Servlet.class,
    property = {
        "sling.servlet.paths=/bin/update-api-configuration",
        "sling.servlet.methods=POST"
    }
)
public class ApiConfigurationServlet extends SlingAllMethodsServlet {

    private static final long serialVersionUID = 1L;

    private static final Logger LOG =
            LoggerFactory.getLogger(ApiConfigurationServlet.class);

    @Reference
    private PageConfigurationUpdateService updateService;

    @Override
    protected void doPost(
            SlingHttpServletRequest request,
            SlingHttpServletResponse response) throws IOException {

        try {
            updateService.updateConfiguredPage();

            response.setStatus(SlingHttpServletResponse.SC_OK);
            response.setContentType("text/plain");
            response.getWriter().write(
                    "API configuration properties updated successfully.");

        } catch (IllegalArgumentException e) {
            LOG.warn("Invalid API configuration: {}", e.getMessage());

            response.sendError(
                    SlingHttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage());

        } catch (LoginException | PersistenceException e) {
            LOG.error("Unable to update page properties.", e);

            response.sendError(
                    SlingHttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to update page properties.");

        } catch (Exception e) {
            LOG.error("Unexpected error while updating page properties.", e);

            response.sendError(
                    SlingHttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unexpected error while updating page properties.");
        }
    }
}