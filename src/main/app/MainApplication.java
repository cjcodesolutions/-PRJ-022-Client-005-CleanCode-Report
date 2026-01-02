package main.app;

public class MainApplication {
    public static void main(String[] args) {
        // Initialize dependencies
        ApplicationContext context = new ApplicationContext();

        // Initialize the application
        ApplicationInitializer initializer = new ApplicationInitializer(context);
        initializer.initialize();

        // Run the main loop
        UserInteraction userInteraction = new UserInteraction(context);
        userInteraction.run();
    }
}
