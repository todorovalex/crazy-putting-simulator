package phase2;

public class Perlin {

    public double DotGridGradient(int ix, int iy, double x, double y){
        // radnom gradient
        Vector gradient = Vector.randomGradient(ix, iy);

        //compute distance
        double dx = x - (double) ix;
        double dy = y - (double) iy;

        // dout product

        return dx * gradient.x + dy * gradient.y;
    }

    // interpoltion fucnton
    public double interpolate (double a0, double a1, double w){
        return (a1 - a0) * (3.0d - w * 2.0d) * w * w + a0;
    }

    public double generatePerlin(double x, double y){
        // corners
        int x0 = (int) Math.floor(x);
        int y0 = (int) Math.floor(y);
        int x1 = x0+1;
        int y1 = y0+1;

        //interpolation wieghts
        double sx = x - (double)x0;
        double sy = y - (double)y0;

        // compute adn interpolate top 2 corners
        double n0 = DotGridGradient(x0,y0,x,y);
        double n1 = DotGridGradient(x1,y0,x,y);
        double ix0 = interpolate(n0,n1,sx);

        // compute adn interpolate bottom 2 corners
        double n2 = DotGridGradient(x0,y1,x,y);
        double n3 = DotGridGradient(x1,y1,x,y);
        double ix1 = interpolate(n2,n3,sx);

        // Final step: interpolat ebetween these two values by horizontal

        double value = interpolate(ix0,ix1,sy);

        return value;
    }

}