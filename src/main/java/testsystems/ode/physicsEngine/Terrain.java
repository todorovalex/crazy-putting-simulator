package testsystems.ode.physicsEngine;

/**
 * Interface for a 2D terrain height profile for the golf game.
 */
public interface Terrain {
    /**
     * Returns the height of the terrain at (x, y).
     */
    double height(double x, double y);

    /**
     * Returns the partial derivative of height with respect to x at (x, y).
     */
    double dhdx(double x, double y);

    /**
     * Returns the partial derivative of height with respect to y at (x, y).
     */
    double dhdy(double x, double y);





    
}

 
