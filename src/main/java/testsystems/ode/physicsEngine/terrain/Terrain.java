package testsystems.ode.physicsEngine.terrain;

public interface Terrain {
    double height(double x, double y);
    double dhdx(double x, double y);
    double dhdy(double x, double y);
}
