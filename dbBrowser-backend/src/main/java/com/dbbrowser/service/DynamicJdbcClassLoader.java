package com.dbbrowser.service;



import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;

public class DynamicJdbcClassLoader extends URLClassLoader {

    public DynamicJdbcClassLoader(URL[] urls, ClassLoader parent) {
        super(urls, parent);
    }

    @Override
    protected Class<?> findClass(String name) throws ClassNotFoundException {
        return super.findClass(name);
    }

    public void addJar(File jarFile) throws Exception {
        addURL(jarFile.toURI().toURL());
    }
}
