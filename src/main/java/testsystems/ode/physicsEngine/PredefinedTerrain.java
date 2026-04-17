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
        switch (name) {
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

            default:
                throw new IllegalArgumentException("Unknown terrain: " + name);
        }
    }
}