
public class HorizonHRPlatformInfo {

    public static void main(String[] args) {

        System.out.println("==================================");
        System.out.println("       HORIZONHR PLATFORM INFO");
        System.out.println("==================================");

        // Java version
        System.out.println("Java Version: "
                + System.getProperty("java.version"));

        // Operating system
        System.out.println("Operating System: "
                + System.getProperty("os.name"));

        // Available processors
        System.out.println("Available Processors: "
                + Runtime.getRuntime().availableProcessors());

        // JVM memory information
        Runtime runtime = Runtime.getRuntime();

        long maxMemory = runtime.maxMemory();
        long freeMemory = runtime.freeMemory();
        long totalMemory = runtime.totalMemory();

        System.out.println("\nJVM MEMORY INFORMATION");

        System.out.println("Maximum Memory: "
                + maxMemory / (1024 * 1024) + " MB");

        System.out.println("Total Memory: "
                + totalMemory / (1024 * 1024) + " MB");

        System.out.println("Free Memory: "
                + freeMemory / (1024 * 1024) + " MB");

        System.out.println("==================================");
    }
}
