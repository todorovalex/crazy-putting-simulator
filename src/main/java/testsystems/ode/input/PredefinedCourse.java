package testsystems.ode.input;

/**
 * Seven predefined flat-terrain courses that require wall bounces.
 */
public class PredefinedCourse {

    public static String[] getAvailableCourses() {
        return new String[]{
            "-- Custom --",
            "Map 1", "Map 2", "Map 3",
            "Map 4", "Map 5", "Map 6"
        };
    }

    public static String[] getFlatCourses() {
        return new String[]{"Map 1", "Map 2", "Map 3"};
    }

    public static String[] getHillyCourses() {
        return new String[]{"Map 4", "Map 5", "Map 6"};
    }

    public static CourseConfig load(String name) {
        if (name == null) return null;
        switch (name) {
            case "Map 1": return buildMirror();
            case "Map 2": return buildZShot();
            case "Map 3": return buildSlant();
            case "Map 4": return buildSteepHill();
            case "Map 5": return buildGentleHill();
            case "Map 6": return buildHillWithObstacle();
            default: return null;
        }
    }

   
    private static CourseConfig buildMirror() {
        CourseConfig c = new CourseConfig();
        c.setHeightFunctionName("Flat");
        c.setStartX(4.0);  c.setStartY(4.0);
        c.setTargetX(4.0); c.setTargetY(16.0);
        c.setTargetRadius(0.1);
        c.setKineticFriction(0.02);
        c.setStaticFriction(0.05);
        addBorderWalls(c);
        // Water: x=2..6, y=7.5..12.5  blocks direct vertical path AND left border approach
        c.addWater(4.0, 10.0, 4.0, 5.0);
        // Full height internal wall at x=17  the intended bounce surface
        c.addWall(17.0, 10.0, 0.5, 20.0);
        return c;
    }

    private static CourseConfig buildZShot() {
        CourseConfig c = new CourseConfig();
        c.setHeightFunctionName("Flat");
        c.setStartX(3.0);  c.setStartY(3.0);
        c.setTargetX(17.0); c.setTargetY(3.0);
        c.setTargetRadius(0.1);
        c.setKineticFriction(0.02);
        c.setStaticFriction(0.05);
        addBorderWalls(c);
        // Wide water: x=5..15, y=1.75..4.25  blocks direct horizontal path
        c.addWater(10.0, 3.0, 10.0, 2.5);
        // Top-centre water: x=7..12, y=19..20  blocks 1 bounce solution at x=10
        c.addWater(9.5, 19.5, 5.0, 1.0);
        c.addWall(5.0, 15.0, 2.0, 2.0);
        c.addWall(15.0, 7.0, 2.0, 2.0);
        return c;
    }

   
    private static CourseConfig buildSlant() {
        CourseConfig c = new CourseConfig();
        c.setHeightFunctionName("Flat");
        c.setStartX(2.0);  c.setStartY(2.0);
        c.setTargetX(18.0); c.setTargetY(2.0);
        c.setTargetRadius(0.1);
        c.setKineticFriction(0.02);
        c.setStaticFriction(0.05);
        addBorderWalls(c);
        // Water: x=6..14, y=1..3 blocks direct horizontal path
        c.addWater(10.0, 2.0, 8.0, 2.0);
        return c;
    }

 
    private static CourseConfig buildSteepHill() {
        CourseConfig c = new CourseConfig();
        c.setHeightFunctionName("steep_hill");
        c.setStartX(4.0);  c.setStartY(10.0);
        c.setTargetX(10.0); c.setTargetY(10.0);
        c.setTargetRadius(0.5);
        c.setKineticFriction(0.08);
        c.setStaticFriction(0.2);
        addBorderWalls(c);
        return c;
    }

  
    private static CourseConfig buildGentleHill() {
        CourseConfig c = new CourseConfig();
        c.setHeightFunctionName("gentle_hill");
        c.setStartX(5.0);  c.setStartY(10.0);
        c.setTargetX(10.0); c.setTargetY(10.0);
        c.setTargetRadius(0.5);
        c.setKineticFriction(0.08);
        c.setStaticFriction(0.2);
        addBorderWalls(c);
        return c;
    }

   
    private static CourseConfig buildHillWithObstacle() {
        CourseConfig c = new CourseConfig();
        c.setHeightFunctionName("gentle_hill");
        c.setStartX(5.0);  c.setStartY(10.0);
        c.setTargetX(10.0); c.setTargetY(10.0);
        c.setTargetRadius(0.5);
        c.setKineticFriction(0.08);
        c.setStaticFriction(0.2);
        addBorderWalls(c);
        c.addWater(7.5, 10.0, 1.5, 2.0);
        return c;
    }

    private static void addBorderWalls(CourseConfig c) {
        double t = 0.4;
        c.addWall(10.0,  0.0, 20.0, t);   // bottom
        c.addWall(10.0, 20.0, 20.0, t);   // top
        c.addWall( 0.0, 10.0, t, 20.0);   // left
        c.addWall(20.0, 10.0, t, 20.0);   // right
    }
}
