package testsystems.ode.physicsEngine;

/**
 * Interface for a 2D terrain height profile for the golf game.
 */
public interface Terrain {
    double height(double x, double y);
    double dhdx(double x, double y);
    double dhdy(double x, double y);
}
