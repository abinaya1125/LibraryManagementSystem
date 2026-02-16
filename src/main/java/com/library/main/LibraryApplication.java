package com.library.main;

import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import com.library.ui.ConsoleUI;

/**
 * Main application class for the Library Management System
 * This is the entry point of the console-based application
 */
public class LibraryApplication {
    
    public static void main(String[] args) {
        System.out.println("Initializing Library Management System...");
        System.out.println("🔗 Connecting to MySQL database...");
        
        ApplicationContext context = null;
        try {
            context = new AnnotationConfigApplicationContext("com.library");
            
            ConsoleUI consoleUI = context.getBean(ConsoleUI.class);
            
            consoleUI.start();
            
        } catch (Exception e) {
            System.err.println("Error starting the application: " + e.getMessage());
            System.err.println("Please check your database connection and configuration.");
            System.exit(1);
        } finally {
            if (context instanceof AnnotationConfigApplicationContext) {
                ((AnnotationConfigApplicationContext) context).close();
            }
        }
    }
}
