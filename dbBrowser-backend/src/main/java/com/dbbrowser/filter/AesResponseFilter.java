package com.dbbrowser.filter;



import com.dbbrowser.util.AesUtil;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

@Component
public class AesResponseFilter extends OncePerRequestFilter {

    private final AesUtil aesUtil;

    public AesResponseFilter(AesUtil aesUtil) {
        this.aesUtil = aesUtil;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        if (path.startsWith("/api/auth")) return true;
        if (path.startsWith("/api/excel/export")) return true;
        if (path.startsWith("/static/")) return true;
        if (path.startsWith("/assets/")) return true;
        if (path.endsWith(".js") || path.endsWith(".css") || path.endsWith(".ico") || path.endsWith(".html")) return true;
        if (path.equals("/") || path.equals("/favicon.ico")) return true;
        return false;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        System.err.println("[AesResponseFilter] path=" + request.getRequestURI() + " shouldNotFilter=" + shouldNotFilter(request));
        AesResponseWrapper wrapped = new AesResponseWrapper(response);
        filterChain.doFilter(request, wrapped);

        try {
            String body = wrapped.getContentAsString();
            System.err.println("[AesResponseFilter] body=" + body.substring(0, Math.min(200, body.length())));
            String encrypted = aesUtil.encrypt(body);
            byte[] encryptedBytes = encrypted.getBytes(StandardCharsets.UTF_8);

            response.setContentLength(encryptedBytes.length);
            response.setContentType("application/octet-stream");
            response.getOutputStream().write(encryptedBytes);
        } catch (Exception e) {
            System.err.println("[AesResponseFilter] ERROR: " + e.getMessage());
            e.printStackTrace();
            if (!response.isCommitted()) {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.setContentType("application/json");
                try {
                    response.getWriter().write("{\"error\":\"Response encryption failed\"}");
                } catch (IOException ioe) {
                    // response already committed, nothing to do
                }
            }
        }
    }
}
