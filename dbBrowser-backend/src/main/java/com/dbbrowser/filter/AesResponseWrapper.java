package com.dbbrowser.filter;

import javax.servlet.ServletOutputStream;
import javax.servlet.WriteListener;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpServletResponseWrapper;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;

public class AesResponseWrapper extends HttpServletResponseWrapper {

    private final ByteArrayOutputStream buffer;
    private ServletOutputStream out;
    private PrintWriter writer;

    public AesResponseWrapper(HttpServletResponse response) {
        super(response);
        this.buffer = new ByteArrayOutputStream();
    }

    @Override
    public ServletOutputStream getOutputStream() {
        if (out == null) {
            out = new ServletOutputStream() {
                @Override
                public boolean isReady() { return true; }
                @Override
                public void setWriteListener(WriteListener writeListener) {}
                @Override
                public void write(int b) throws IOException {
                    buffer.write(b);
                }
                @Override
                public void write(byte[] b, int off, int len) throws IOException {
                    buffer.write(b, off, len);
                }
            };
        }
        return out;
    }

    @Override
    public PrintWriter getWriter() throws IOException {
        if (writer == null) {
            writer = new PrintWriter(new OutputStreamWriter(getOutputStream(), "UTF-8"), true);
        }
        return writer;
    }

    public String getContentAsString() {
        try {
            if (writer != null) writer.flush();
            return new String(buffer.toByteArray(), "UTF-8");
        } catch (Exception e) {
            return "";
        }
    }
}
