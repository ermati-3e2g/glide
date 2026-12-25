package dev.glide.edge;

// All distances use the same 54-unit canvas as the slider artwork.
final class Clockwork {
    static final int TEETH=8;
    static final float RADIUS=17, TIP=2.65f, ROOT=3.15f;
    static final float PITCH=(float)(2*Math.PI*RADIUS/TEETH);
    private static final double PRESSURE=Math.toRadians(25);
    private static final float HALF=PITCH/4-.17f; // small clearance between flanks
    private static final float ROLL=1.5f;
    private static final float MAX_TRAVEL=.44f*PITCH/(1+ROLL);

    // Positive travel moves the axle up. Clockwise rotation moves the left
    // contact up and the right contact down relative to that moving axle.
    static float angle(float travel) { return travel*ROLL/RADIUS; }
    static float rackTravel(int side,float travel) {
        return -travel+side*ROLL*travel;
    }

    // Even a single Android volume step can span more than one tooth.
    // Keep the faster rack below half a tooth per frame in either direction.
    static float advance(float shown,float target,float span) {
        float delta=target-shown;
        if(Math.abs(delta)*span<=MAX_TRAVEL) return target;
        return shown+Math.copySign(MAX_TRAVEL/span,delta);
    }

    static float rackHalfWidth(float offset) {
        return HALF+offset*(float)Math.tan(PRESSURE);
    }

    // Involute tooth profile matched to the pressure angle of the racks.
    static float toothHalfAngle(float r) {
        double a=Math.acos(Math.min(1,RADIUS*Math.cos(PRESSURE)/r));
        return (float)(HALF/RADIUS+Math.tan(PRESSURE)-PRESSURE-Math.tan(a)+a);
    }
}
