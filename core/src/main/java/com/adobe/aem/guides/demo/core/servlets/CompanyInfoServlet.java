package com.adobe.aem.guides.demo.core.servlets;

import java.io.IOException;

import javax.servlet.Servlet;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ValueMap;
import org.apache.sling.api.servlets.HttpConstants;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletResourceTypes;
import org.osgi.service.component.annotations.Component;

@Component(service = Servlet.class)
@SlingServletResourceTypes(
    resourceTypes = "demo/components/companyinformation",
    methods = HttpConstants.METHOD_GET,
    selectors = "info",
    extensions = "json")
public class CompanyInfoServlet extends SlingSafeMethodsServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(SlingHttpServletRequest request,
                         SlingHttpServletResponse response) throws IOException {

        Resource resource = request.getResource();
        ValueMap props = resource.getValueMap();

        String companyName = props.get("companyName", "");
        String yearEstablished = props.get("yearEstablished", "");

        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"companyName\":\"").append(esc(companyName)).append("\",");
        json.append("\"yearEstablished\":\"").append(esc(yearEstablished)).append("\",");
        json.append("\"employees\":[");

        Resource employees = resource.getChild("employees");
        if (employees != null) {
            boolean firstEmployee = true;
            for (Resource emp : employees.getChildren()) {
                ValueMap empProps = emp.getValueMap();

                if (!firstEmployee) {
                    json.append(",");
                }
                firstEmployee = false;

                json.append("{");
                json.append("\"employeeName\":\"")
                    .append(esc(empProps.get("employeeName", ""))).append("\",");
                json.append("\"designation\":\"")
                    .append(esc(empProps.get("designation", ""))).append("\",");
                json.append("\"skills\":[");
                appendSkills(json, emp, empProps);
                json.append("]");
                json.append("}");
            }
        }

        json.append("]}");

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(json.toString());
    }

    /** Skills can be saved as a String[] property or as child nodes, so handle both. */
    private void appendSkills(StringBuilder json, Resource emp, ValueMap empProps) {
        boolean first = true;

        String[] skillArray = empProps.get("skills", String[].class);
        if (skillArray != null) {
            for (String skill : skillArray) {
                if (!first) {
                    json.append(",");
                }
                first = false;
                json.append("\"").append(esc(skill)).append("\"");
            }
            return;
        }

        Resource skillsNode = emp.getChild("skills");
        if (skillsNode != null) {
            for (Resource s : skillsNode.getChildren()) {
                String skill = s.getValueMap().get("skills", "");
                if (!first) {
                    json.append(",");
                }
                first = false;
                json.append("\"").append(esc(skill)).append("\"");
            }
        }
    }

    private String esc(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r")
                    .replace("\t", "\\t");
    }
}
