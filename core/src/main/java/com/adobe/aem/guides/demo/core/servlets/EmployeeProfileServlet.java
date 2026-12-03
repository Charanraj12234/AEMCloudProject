package com.adobe.aem.guides.demo.core.servlets;

import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.servlet.Servlet;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ValueMap;
import org.apache.sling.api.servlets.HttpConstants;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletResourceTypes;
import org.osgi.service.component.annotations.Component;
import com.google.gson.Gson;
@Component(service = Servlet.class)
@SlingServletResourceTypes(
    resourceTypes = "dam/Asset",
    methods = HttpConstants.METHOD_GET,
    selectors = "employeeprofile",
    extensions = "json")
public class EmployeeProfileServlet extends SlingSafeMethodsServlet {

    private static final long serialVersionUID = 1L;

    private static final Gson GSON = new Gson();
    private static final String MASTER_PATH = "jcr:content/data/master";

    /** JSON key (API name) -> stored property name (fragment model). */
    private static final Map<String, String> FIELDS = new LinkedHashMap<>();
    static {
        FIELDS.put("employeeName", "employeeName");
        FIELDS.put("email", "eMail");
        FIELDS.put("contactNo", "contactNo");
        FIELDS.put("gender", "gender");
    }

    @Override
    protected void doGet(SlingHttpServletRequest request,
                         SlingHttpServletResponse response) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        Resource master = request.getResourceResolver()
                .getResource(request.getResource(), MASTER_PATH);

        if (master == null) {
            response.setStatus(SlingHttpServletResponse.SC_BAD_REQUEST);
            write(response, Collections.singletonMap("error", "The resource is not a Content Fragment"));
            return;
        }

        ValueMap values = master.getValueMap();
        Map<String, Object> result = new LinkedHashMap<>();
        FIELDS.forEach((jsonKey, property) -> result.put(jsonKey, values.get(property, Object.class)));

        write(response, result);
    }

    private static void write(SlingHttpServletResponse response, Object body) throws IOException {
        response.getWriter().write(GSON.toJson(body));
    }
}