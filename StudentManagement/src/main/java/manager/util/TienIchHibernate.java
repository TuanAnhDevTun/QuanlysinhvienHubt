/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package manager.util;

import java.security.Security;
import org.hibernate.cfg.AnnotationConfiguration;
import org.hibernate.SessionFactory;

/**
 * Hibernate Utility class with a convenient method to get Session Factory
 * object.
 *
 * @author Dell
 */
public class TienIchHibernate {

    private static final SessionFactory sessionFactory;

    private static void enableLegacyTlsForSqlServer2014() {
        String disabled = Security.getProperty("jdk.tls.disabledAlgorithms");
        if (disabled != null && !disabled.isEmpty()) {
            String updated = disabled
                    .replaceAll("(?i)\\bTLSv1(\\.1)?\\b\\s*,?\\s*", "")
                    .replaceAll("(?i)TLS_RSA_\\*\\s*,?\\s*", "")
                    .replaceAll(",\\s*,", ",")
                    .replaceAll("^\\s*,\\s*|,\\s*$", "");
            Security.setProperty("jdk.tls.disabledAlgorithms", updated);
        }
    }

    static {
        try {
            enableLegacyTlsForSqlServer2014();
            // Create the SessionFactory from standard (hibernate.cfg.xml) 
            // config file.
            AnnotationConfiguration configuration = new AnnotationConfiguration().configure();
            String password = System.getenv("QLSV_DB_PASSWORD");
            if (password != null) {
                configuration.setProperty("hibernate.connection.password", password);
            }
            sessionFactory = configuration.buildSessionFactory();
        } catch (Throwable ex) {
            // Log the exception. 
            System.err.println("Initial SessionFactory creation failed." + ex);
            throw new ExceptionInInitializerError(ex);
        }
    }
    
    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }
}
