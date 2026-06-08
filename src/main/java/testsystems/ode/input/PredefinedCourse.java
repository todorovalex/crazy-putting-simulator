package testsystems.ode.input;

public class PredefinedCourse {

    public static String[] getAvailableCourses() {
        return new String[]{
            "-- Custom --",
            "Map 1",  "Map 2",  "Map 3",
            "Map 4",  "Map 5",  "Map 6",
            "Map 7",  "Map 8",  "Map 9",
            "Map 10", "Map 11", "Map 12",
            "Map 13"
        };
    }

    public static String[] getFlatCourses() {
        return new String[]{"Map 1", "Map 2", "Map 3", "Map 7", "Map 8", "Map 9", "Map 10", "Map 11", "Map 12", "Map 13"};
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
            case "Map 6": return buildBankRight();
            case "Map 7": return buildTwoGates();
            case "Map 8":  return buildHook();
            case "Map 9": return buildWaterMaze();
            case "Map 10": return buildWallMaze1();
            case "Map 11": return buildWallMaze2();
            case "Map 12": return buildWallMaze3();
            case "Map 13": return buildWallMaze4();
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
        c.addWater(4.0, 10.0, 4.0, 5.0);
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
        c.addWater(10.0, 3.0, 10.0, 2.5);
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

    private static CourseConfig buildBankRight() {
        CourseConfig c = new CourseConfig();
        c.setHeightFunctionName("Flat");
        c.setStartX(3.0);  c.setStartY(5.0);
        c.setTargetX(3.0); c.setTargetY(15.0);
        c.setTargetRadius(0.1);
        c.setKineticFriction(0.02);
        c.setStaticFriction(0.05);
        addBorderWalls(c);
        c.addWater(3.0, 10.0, 2.5, 6.0);
        c.addWater(10.0, 19.5, 8.0, 1.0);
        c.addSand(10.0, 10.0, 6.0, 4.0, 0.15, 0.25);
        c.addWall(16.0, 16.0, 2.0, 4.0);
        return c;
    }


    private static CourseConfig buildTwoGates() {
        CourseConfig c = new CourseConfig();
        c.setHeightFunctionName("Flat");
        c.setStartX(10.0); c.setStartY(2.0);
        c.setTargetX(10.0); c.setTargetY(18.0);
        c.setTargetRadius(0.1);
        c.setKineticFriction(0.02);
        c.setStaticFriction(0.05);
        addBorderWalls(c);
        c.addWater(9.0, 9.0, 4.0, 4.0);
        c.addWater(9.0, 15.0, 4.0, 4.0);
        c.addWall(17.0, 17.0, 2.0, 4.0);
        return c;
    }


    private static CourseConfig buildHook() {
        CourseConfig c = new CourseConfig();
        c.setHeightFunctionName("Flat");
        c.setStartX(3.0);  c.setStartY(3.0);
        c.setTargetX(17.0); c.setTargetY(15.0);
        c.setTargetRadius(0.1);
        c.setKineticFriction(0.02);
        c.setStaticFriction(0.05);
        addBorderWalls(c);
        c.addWater(10.0, 9.0, 4.0, 4.0);
        c.addSand(5.0, 14.0, 4.0, 4.0, 0.15, 0.25);
        c.addWall(16.0, 7.0, 2.0, 4.0);
        return c;
    }
  

    private static CourseConfig buildWaterMaze() {
        CourseConfig c = new CourseConfig();
        c.setHeightFunctionName("Flat");
        c.setStartX(2.0);  c.setStartY(18.0);
        c.setTargetX(18.0); c.setTargetY(2.0);
        c.setTargetRadius(0.5);
        c.setKineticFriction(0.02);
        c.setStaticFriction(0.05);
        addBorderWalls(c);
        c.addWater(14.0, 18.0, 4.0, 4.0);
        c.addWater(18.0, 18.0, 4.0, 4.0);
        c.addWater( 2.0, 14.0, 4.0, 4.0);
        c.addWater( 6.0, 14.0, 4.0, 4.0);
        c.addWater(18.0, 14.0, 4.0, 4.0);
        c.addWater( 2.0, 10.0, 4.0, 4.0);
        c.addWater( 6.0, 10.0, 4.0, 4.0);
        c.addWater(10.0, 10.0, 4.0, 4.0);
        c.addWater(18.0, 10.0, 4.0, 4.0);
        c.addWater( 2.0,  6.0, 4.0, 4.0);
        c.addWater( 6.0,  6.0, 4.0, 4.0);
        c.addWater(10.0,  6.0, 4.0, 4.0);
        c.addWater( 2.0,  2.0, 4.0, 4.0);
        c.addWater( 6.0,  2.0, 4.0, 4.0);
        c.addWater(10.0,  2.0, 4.0, 4.0);
        c.addWater(14.0,  2.0, 4.0, 4.0);
        return c;
    }

    private static CourseConfig buildWallMaze1() {
        CourseConfig c = new CourseConfig();
        c.setHeightFunctionName("Flat");
        c.setStartX(2.0);  c.setStartY(18.0);
        c.setTargetX(18.0); c.setTargetY(3.0);
        c.setTargetRadius(0.5);
        c.setKineticFriction(0.02);
        c.setStaticFriction(0.05);
        addBorderWalls(c);
        c.addWall(14.0, 18.0, 4.0, 4.0);
        c.addWall(18.0, 18.0, 4.0, 4.0);
        c.addWall( 2.0, 14.0, 4.0, 4.0);
        c.addWall( 6.0, 14.0, 4.0, 4.0);
        c.addWall(14.0, 14.0, 4.0, 4.0);
        c.addWall(18.0, 14.0, 4.0, 4.0);
        c.addWall( 2.0, 10.0, 4.0, 4.0);
        c.addWall( 6.0, 10.0, 4.0, 4.0);
        c.addWall( 2.0,  6.0, 4.0, 4.0);
        c.addWall( 6.0,  6.0, 4.0, 4.0);
        c.addWall(10.0,  6.0, 4.0, 4.0);
        c.addWall(14.0,  6.0, 4.0, 4.0);
        c.addWall( 2.0,  2.0, 4.0, 4.0);
        c.addWall( 6.0,  2.0, 4.0, 4.0);
        c.addWall(10.0,  2.0, 4.0, 4.0);
        c.addWall(14.0,  2.0, 4.0, 4.0);
        return c;
    }

    private static CourseConfig buildWallMaze2() {
        CourseConfig c = new CourseConfig();
        c.setHeightFunctionName("Flat");
        c.setStartX(4.60);  c.setStartY(18.0);
        c.setTargetX(18.0); c.setTargetY(4.5);
        c.setTargetRadius(0.5);
        c.setKineticFriction(0.02);
        c.setStaticFriction(0.05);
        addBorderWalls(c);
        c.addWall( 2.0, 14.0, 4.0, 4.0);
        c.addWall( 6.0, 14.0, 4.0, 4.0);
        c.addWall(10.0, 14.0, 4.0, 4.0);
        c.addWall(14.0, 14.0, 4.0, 4.0);
        c.addWall( 2.0, 10.0, 4.0, 4.0);
        c.addWall( 6.0, 10.0, 4.0, 4.0);
        c.addWall(10.0, 10.0, 4.0, 4.0);
        c.addWall(14.0, 10.0, 4.0, 4.0);
        c.addWall( 2.0,  6.0, 4.0, 4.0);
        c.addWall( 6.0,  6.0, 4.0, 4.0);
        c.addWall(10.0,  6.0, 4.0, 4.0);
        c.addWall(14.0,  6.0, 4.0, 4.0);
        c.addWall( 2.0,  2.0, 4.0, 4.0);
        c.addWall( 6.0,  2.0, 4.0, 4.0);
        c.addWall(10.0,  2.0, 4.0, 4.0);
        c.addWall(14.0,  2.0, 4.0, 4.0);
        return c;
    }

    private static CourseConfig buildWallMaze3() {
        CourseConfig c = new CourseConfig();
        c.setHeightFunctionName("Flat");
        c.setStartX(2.0);  c.setStartY(19.0);
        c.setTargetX(19.25); c.setTargetY(2.0);
        c.setTargetRadius(0.5);
        c.setKineticFriction(0.02);
        c.setStaticFriction(0.05);
        addBorderWalls(c);
        c.addWall( 6.0, 18.0, 4.0, 4.0);
        c.addWall(10.0, 18.0, 4.0, 4.0);
        c.addWall(14.0, 18.0, 4.0, 4.0);
        c.addWall(18.0, 18.0, 4.0, 4.0);
        c.addWall( 6.0, 14.0, 4.0, 4.0);
        c.addWall(10.0, 14.0, 4.0, 4.0);
        c.addWall(14.0, 14.0, 4.0, 4.0);
        c.addWall(18.0, 14.0, 4.0, 4.0);
        c.addWall(18.0, 10.0, 4.0, 4.0);
        c.addWall( 2.0,  6.0, 4.0, 4.0);
        c.addWall( 6.0,  6.0, 4.0, 4.0);
        c.addWall(10.0,  6.0, 4.0, 4.0);
        c.addWall(18.0,  6.0, 4.0, 4.0);
        c.addWall( 2.0,  2.0, 4.0, 4.0);
        c.addWall( 6.0,  2.0, 4.0, 4.0);
        c.addWall(10.0,  2.0, 4.0, 4.0);
        return c;
    }

    private static CourseConfig buildWallMaze4() {
        CourseConfig c = new CourseConfig();
        c.setHeightFunctionName("Flat");
        c.setStartX(2.0);  c.setStartY(18.0);
        c.setTargetX(18.0); c.setTargetY(2.0);
        c.setTargetRadius(0.5);
        c.setKineticFriction(0.02);
        c.setStaticFriction(0.05);
        addBorderWalls(c);
        c.addWall( 6.0, 18.0, 4.0, 4.0);
        c.addWall(10.0, 18.0, 4.0, 4.0);
        c.addWall(14.0, 18.0, 4.0, 4.0);
        c.addWall(18.0, 18.0, 4.0, 4.0);
        c.addWall(10.0, 14.0, 4.0, 4.0);
        c.addWall(14.0, 14.0, 4.0, 4.0);
        c.addWall(18.0, 14.0, 4.0, 4.0);
        c.addWall( 2.0, 10.0, 4.0, 4.0);
        c.addWall(14.0, 10.0, 4.0, 4.0);
        c.addWall(18.0, 10.0, 4.0, 4.0);
        c.addWall( 2.0,  6.0, 4.0, 4.0);
        c.addWall( 6.0,  6.0, 4.0, 4.0);
        c.addWall(18.0,  6.0, 4.0, 4.0);
        c.addWall( 2.0,  2.0, 4.0, 4.0);
        c.addWall( 6.0,  2.0, 4.0, 4.0);
        c.addWall(10.0,  2.0, 4.0, 4.0);
        return c;
    }

    private static void addBorderWalls(CourseConfig c) {
        double t = 0.4;
        c.addWall(10.0,  0.0, 20.0, t);
        c.addWall(10.0, 20.0, 20.0, t);
        c.addWall( 0.0, 10.0, t, 20.0);
        c.addWall(20.0, 10.0, t, 20.0);
    }
}
