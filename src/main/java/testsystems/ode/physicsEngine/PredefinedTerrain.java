package testsystems.ode.physicsEngine;

/**
 * Provides predefined terrain profiles for the golf game.
 * Each terrain has analytical derivatives pre-computed to use less compute
 *
 * To add a new terrain, add a case in fromName() and implement
 * the three methods: height, dhdx, dhdy.
 */
public class PredefinedTerrain {

    /**
     * Returns a Terrain object matching the given name.
     * Names must match exactly what CourseConfig.getAvailableFunctions() returns.
     *
     * @param name the name of the terrain (ex: "flat", "phase2test"-from manual)
     * @return the corresponding Terrain implementation
     * @throws IllegalArgumentException if the name is not recognised
     */
    public static Terrain fromName(String name) {

    if (name == null) {
        throw new IllegalArgumentException("Terrain name cannot be null");
    }

    switch (name.toLowerCase()) {

        case "flat":
            return new Terrain() {
                @Override
                public double height(double x, double y) {
                    return 0.0;
                }
                @Override
                public double dhdx(double x, double y) {
                    return 0.0;
                }
                @Override
                public double dhdy(double x, double y) {
                    return 0.0;
                }
            };

        case "hill":
            return new Terrain() {
                @Override
                public double height(double x, double y) {
                    // Example hill: Gaussian bump
                    return Math.exp(-0.05 * ((x-10)*(x-10) + (y-10)*(y-10)));
                }
                @Override
                public double dhdx(double x, double y) {
                    return -0.1  * (x-10) * Math.exp(-0.05 * ((x-10)*(x-10) + (y-10)*(y-10)));
                }
                @Override
                public double dhdy(double x, double y) {
                    return -0.1 * (y-10) * Math.exp(-0.05 * ((x-10)*(x-10) + (y-10)*(y-10)));
                }
            };

        case "valley":
            return new Terrain() {
                @Override
                public double height(double x, double y) {
                    // Valley = negative hill
                    return 1.0 - 1.5 * Math.exp(-0.05 * ((x-10)*(x-10) + (y-10)*(y-10)));
                }
                @Override
                public double dhdx(double x, double y) {
                    return 0.15 * (x-10) * Math.exp(-0.05 * ((x-10)*(x-10) + (y-10)*(y-10)));
                }
                @Override
                public double dhdy(double x, double y) {
                    return 0.15 * (y-10) * Math.exp(-0.05 * ((x-10)*(x-10) + (y-10)*(y-10)));
                }
            };

        case "phase2test":
            return new Terrain() {
                @Override
                public double height(double x, double y) {
                    return 0.25 * Math.sin((x + y) / 10.0) + 1.0;
                }
                @Override
                public double dhdx(double x, double y) {
                    return 0.025 * Math.cos((x + y) / 10.0);
                }
                @Override
                public double dhdy(double x, double y) {
                    return 0.025 * Math.cos((x + y) / 10.0);
                }
            };

        case "gentle_slope":
            return new Terrain() {
                @Override
                public double height(double x, double y) {
                    return 0.1 * (x + y);
                }
                @Override
                public double dhdx(double x, double y) {
                    return 0.1;
                }
                @Override
                public double dhdy(double x, double y) {
                    return 0.1;
                }
            };
        case "golf_course":
            return new Terrain() {
                @Override
                public double height(double x, double y) {
                    return 5 * Math.sin(x*x - y*y);
                }
                @Override
                public double dhdx(double x, double y) {
                    return 10 * x * Math.cos(x*x - y*y);
                }
                @Override
                public double dhdy(double x, double y) {
                    return -10 * y * Math.cos(x*x - y*y);
                }
            };

        default:
            throw new IllegalArgumentException("Unknown terrain: " + name);
    }
}
}