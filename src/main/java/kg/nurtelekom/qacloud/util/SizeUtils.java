package kg.nurtelekom.qacloud.util;

public class SizeUtils {
    private static final double BYTES_IN_GB = 1024.0 * 1024 * 1024;
    private static final double BYTES_IN_MB = 1024.0 * 1024.0;


    public static double bytesToGB(double bytes) {
        double gb = bytes / BYTES_IN_GB;
        return Math.round(gb * 100.0) / 100.0;
    }

    public static double bytesToMB(double bytes) {
        double mb = bytes / BYTES_IN_MB;
        return Math.round(mb * 100.0) / 100.0;
    }
}
