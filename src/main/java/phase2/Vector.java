package phase2;

public class Vector{
    public double x;
    public double y;
    //constr
    public Vector( double x, double y){
        this.x = x;
        this.y = y;
    }

    //radnom gradietn function
    public static Vector randomGradient(int ix, int iy){
        final int w = 32;
        final int s = w/2;

        int a = ix;
        int b = iy;

        a *= 3284157443L;

        b ^= (int)((a << s) | ((a & 0xffffffffL) >>> (w - s)));
        b *= 1911520717;

        a ^= (int)((b << s) | ((b & 0xffffffffL) >>> (w - s)));
        a *= 2048419325;

        double random = (a & 0xffffffffL) * (Math.PI / (1L << 31));

        double x = Math.cos(random);
        double y = Math.sin(random);

        return new Vector(x, y);

    }

}