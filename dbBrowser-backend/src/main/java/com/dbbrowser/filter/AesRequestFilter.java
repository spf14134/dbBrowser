package com.dbbrowser.filter;



import com.dbbrowser.util.AesUtil;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.util.regex.Pattern;

@Component
public class AesRequestFilter extends OncePerRequestFilter {

    private static final Pattern EXCLUDE_PATTERNS = Pattern.compile(
            "^/api/auth(/.*)?$"
    );

    private final AesUtil aesUtil;

    public AesRequestFilter(AesUtil aesUtil) {
        this.aesUtil = aesUtil;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        if (HttpMethod.OPTIONS.matches(request.getMethod())) return true;
        return EXCLUDE_PATTERNS.matcher(path).matches();
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if (request.getContentType() == null) {
            filterChain.doFilter(request, response);
            return;
        }

        if (request.getContentType().contains("application/x-www-form-urlencoded")) {
            filterChain.doFilter(request, response);
            return;
        }

        if (request.getContentType().contains("multipart/form-data")) {
            filterChain.doFilter(request, response);
            return;
        }

        String body = readBody(request);
        if (body == null || body.isEmpty()) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            System.err.println("[AesRequestFilter] contentType=" + request.getContentType() + " bodyLen=" + body.length());
            String decrypted = aesUtil.decrypt(body);
            System.err.println("[AesRequestFilter] decrypted OK: " + decrypted.substring(0, Math.min(100, decrypted.length())));
            AesHttpRequestWrapper wrapped = new AesHttpRequestWrapper(request, decrypted, "application/json;charset=UTF-8");
            filterChain.doFilter(wrapped, response);
        } catch (Exception e) {
            System.err.println("[AesRequestFilter] decrypt FAILED: " + e.getClass().getName() + ": " + e.getMessage());
            e.printStackTrace();
            // Not encrypted or decryption failed, pass original body through
            AesHttpRequestWrapper wrapped = new AesHttpRequestWrapper(request, body, request.getContentType());
            filterChain.doFilter(wrapped, response);
        }
    }

    private String readBody(HttpServletRequest request) throws IOException {
        try (InputStream is = request.getInputStream();
             ByteArrayOutputStream buffer = new ByteArrayOutputStream()) {
            byte[] data = new byte[8192];
            int n;
            while ((n = is.read(data)) != -1) {
                buffer.write(data, 0, n);
            }
            return buffer.toString("UTF-8");
        }
    }
}
