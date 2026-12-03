package com.adobe.aem.guides.demo.core.servlets;

import java.io.IOException;

import javax.jcr.Session;
import javax.servlet.Servlet;
import javax.servlet.http.HttpServletResponse;

import org.apache.jackrabbit.api.security.user.Authorizable;
import org.apache.jackrabbit.api.security.user.Group;
import org.apache.jackrabbit.api.security.user.UserManager;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.osgi.service.component.annotations.Component;

@Component(
    service = Servlet.class,
    property = {
        "sling.servlet.paths=/bin/check-access",
        "sling.servlet.methods=GET"
    }
)
public class AccessCheckServlet extends SlingSafeMethodsServlet {

    private static final long serialVersionUID = 1L;

    private static final String GROUP_ID = "access";

    @Override
    protected void doGet(
            SlingHttpServletRequest request,
            SlingHttpServletResponse response) throws IOException {

        response.setContentType("text/plain");
        response.setCharacterEncoding("UTF-8");

        ResourceResolver resourceResolver = request.getResourceResolver();

        // Get the current logged-in user from the JCR session.
        Session session = resourceResolver.adaptTo(Session.class);

        if (session == null) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("Unable to retrieve the current session.");
            return;
        }

        String userId = session.getUserID();

        // Retrieve AEM UserManager.
        UserManager userManager = resourceResolver.adaptTo(UserManager.class);

        if (userManager == null) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("Unable to retrieve UserManager.");
            return;
        }

        try {
            // Retrieve the logged-in user.
            Authorizable user = userManager.getAuthorizable(userId);

            // Retrieve the access group.
            Authorizable groupAuthorizable =
                    userManager.getAuthorizable(GROUP_ID);

            if (user == null || !(groupAuthorizable instanceof Group)) {
                response.getWriter().write(
                        "User " + userId + " doesn't have access.");
                return;
            }

            Group accessGroup = (Group) groupAuthorizable;

            // Check whether the user belongs to the access group.
            if (accessGroup.isMember(user)) {
                response.getWriter().write(
                        "User " + userId + " has access.");
            } else {
                response.getWriter().write(
                        "User " + userId + " doesn't have access.");
            }

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write(
                    "Error while checking group membership.");
        }
    }
}
