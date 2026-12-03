package com.adobe.aem.guides.demo.core.servlets;

import java.io.IOException;

import javax.servlet.Servlet;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.osgi.service.component.annotations.Component;

@Component(
    service = Servlet.class,
    property = {
        "sling.servlet.paths=/bin/charan",
        "sling.servlet.methods=GET"
    })
public class PathServlet extends SlingSafeMethodsServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(SlingHttpServletRequest request,
                         SlingHttpServletResponse response) throws IOException {
        // String name = request.getParameter("name");
        // if (name == null || name.isEmpty()) {
        //     name = "guest";
        // }
        // name = name.replace("\\", "\\\\").replace("\"", "\\\"");

        response.setContentType("text/plain");
        // response.setCharacterEncoding("UTF-8");
        // response.getWriter().write(
        //     "{\"type\":\"path-based\",\"message\":\"Hello " + name + "\"}");
        response.getWriter().write("Hello from PathServlet");
    }
}
