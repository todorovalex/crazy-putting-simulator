package testsystems.ode.systems;

/**
 * Utility class for numerical differentiation.
 * Computes partial derivatives of any TerrainFunction using central differences.
 */
public class NumericalDifferentiator {

    private static final double EPS = 1e-5;

    /**
     * Computes dh/dx at position (x, y).
     *
     * @param terrain the terrain height function
     * @param x       horizontal position
     * @param y       vertical position
     * @return dh/dx at (x, y)
     */
    public static double dhdx(TerrainFunction terrain, double x, double y) {
        return (terrain.height(x + EPS, y) - terrain.height(x - EPS, y)) / (2 * EPS);
    }

    /**
     * Computes dh/dy at position (x, y).
     *
     * @param terrain the terrain height function
     * @param x       horizontal position
     * @param y       vertical position
     * @return dh/dy at (x, y)
     */
    public static double dhdy(TerrainFunction terrain, double x, double y) {
        return (terrain.height(x, y + EPS) - terrain.height(x, y - EPS)) / (2 * EPS);
    }

    /**
     * Computes the slope magnitude sqrt((dh/dx)^2 + (dh/dy)^2) at (x, y).
     * Used for static friction check.
     *
     * @param terrain the terrain height function
     * @param x       horizontal position
     * @param y       vertical position
     * @return slope magnitude at (x, y)
     */
    public static double slopeMagnitude(TerrainFunction terrain, double x, double y) {
        double sx = dhdx(terrain, x, y);
        double sy = dhdy(terrain, x, y);
        return Math.sqrt(sx * sx + sy * sy);
    }
}