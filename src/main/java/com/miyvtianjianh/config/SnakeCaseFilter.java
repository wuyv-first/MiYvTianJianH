package com.miyvtianjianh.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class SnakeCaseFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        chain.doFilter(new CamelCaseRequest(req), response);
    }

    static String toCamel(String snake) {
        if (snake == null) return null;
        StringBuilder sb = new StringBuilder(snake.length());
        boolean up = false;
        for (int i = 0; i < snake.length(); i++) {
            char c = snake.charAt(i);
            if (c == '_') {
                up = true;
            } else {
                sb.append(up ? Character.toUpperCase(c) : c);
                up = false;
            }
        }
        return sb.toString();
    }

    private static class CamelCaseRequest extends HttpServletRequestWrapper {
        private final Map<String, String[]> converted;
        private final Map<String, String[]> convertedLowerKey;

        CamelCaseRequest(HttpServletRequest req) {
            super(req);
            this.converted = new LinkedHashMap<>();
            this.convertedLowerKey = new LinkedHashMap<>();
            for (Map.Entry<String, String[]> e : req.getParameterMap().entrySet()) {
                String camel = toCamel(e.getKey());
                converted.put(camel, e.getValue());
                convertedLowerKey.put(e.getKey().toLowerCase(), e.getValue());
            }
        }

        @Override
        public Enumeration<String> getParameterNames() {
            return Collections.enumeration(converted.keySet());
        }

        @Override
        public Map<String, String[]> getParameterMap() {
            return converted;
        }

        @Override
        public String[] getParameterValues(String name) {
            if (converted.containsKey(name)) return converted.get(name);
            return convertedLowerKey.get(name.toLowerCase());
        }

        @Override
        public String getParameter(String name) {
            String[] vals = getParameterValues(name);
            return (vals != null && vals.length > 0) ? vals[0] : null;
        }
    }
}