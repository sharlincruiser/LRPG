package org.rdx.lrpg;

public class Log {
    public static boolean debug = false;
    public static boolean trace = false;
    
    public static void info(String line) {
        System.out.println(line);
    }
    
    public static void debug(String line) {
        if(debug) {
            System.out.println("Debug: " + line);
        }
    }

    public static void error(String line) {
        System.out.println("!! Error: " + line);
    }

    public static void warn(String line) {
        System.out.println("Warn: " + line);
    }

    public static void trace(String line) {
        if(trace) {
            System.out.println("Trace: " + line);
        }
    }
}
