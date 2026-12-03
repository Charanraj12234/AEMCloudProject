package com.adobe.aem.guides.demo.core.servlets;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.Servlet;

import com.day.cq.dam.api.Asset;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;

import org.osgi.service.component.annotations.Component;

@Component(
    service = Servlet.class,
    property = {
        "sling.servlet.paths=/bin/profiles/images1",
        "sling.servlet.methods=GET"
    }
)
public class ProfilesImageServlet extends SlingSafeMethodsServlet {

    private static final long serialVersionUID = 1L;

    private static final String DAM_PATH = "/content/dam/images1";

    @Override
    protected void doGet(
            SlingHttpServletRequest request,
            SlingHttpServletResponse response) throws IOException {

        List<Map<String, String>> assets = new ArrayList<>();

        Resource folder = request.getResourceResolver().getResource(DAM_PATH);

        if (folder == null) {
            response.sendError(404, "Images folder not found");
            return;
        }

        for (Resource resource : folder.getChildren()) {

            Asset asset = resource.adaptTo(Asset.class);

            if (asset != null) {
                Map<String, String> image = new HashMap<>();

                image.put("name", asset.getName());
                image.put("path", asset.getPath());

                assets.add(image);
            }
        }

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        new ObjectMapper().writeValue(
                response.getWriter(),
                Map.of("assets", assets)
        );
    }
}
