package com.adobe.aem.guides.demo.core.servlets;

import java.io.IOException;
import java.io.PrintWriter;
import java.security.SecureRandom;

import javax.servlet.Servlet;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletResponse;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.osgi.service.component.annotations.Component;

import org.apache.sling.servlets.annotations.SlingServletPaths;

@Component(service = Servlet.class)
@SlingServletPaths("/bin/randomgenerator")
public class RandomGeneratorServlet extends SlingSafeMethodsServlet {

    private static final long serialVersionUID = 1L;

    private static final String DIGITS = "0123456789";
    private static final String LETTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";

    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    protected void doGet(SlingHttpServletRequest request,
                         SlingHttpServletResponse response)
            throws ServletException, IOException {

            response.setContentType("text/plain");
            response.setCharacterEncoding("UTF-8");

            String type = request.getParameter("type");

        PrintWriter out = response.getWriter();

        if (type == null || type.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.write("Please provide type=Number, Letters, or Random");
            return;
        }

        String result;

        switch (type) {

            case "Number":
                result = generateRandom(DIGITS, 6);
                break;

            case "Letters":
                result = generateRandom(LETTERS, 6);
                break;

            case "Random":
                result = generateRandom(DIGITS, 3)
                       + generateRandom(LETTERS, 3);
                break;

            default:
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.write("Invalid type. Use Number, Letters, or Random.");
                return;
        }

        out.write(result);
    }

    private String generateRandom(String characters, int length) {

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < length; i++) {
            int index = RANDOM.nextInt(characters.length());
            result.append(characters.charAt(index));
        }

        return result.toString();
    }
}