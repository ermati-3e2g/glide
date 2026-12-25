package dev.glide.edge;

// Run with a JDK alongside Clockwork.java. No Android device or test library needed.
public final class ClockworkTest {
    public static void main(String[] args) {
        int frames=0;
        for(int steps:new int[]{15,25,100}) {
            for(float span:new float[]{46,88,95,130}) {
                float shown=0;
                for(int step=1;step<=steps*2;step++) {
                    float target=Math.min(step,steps*2-step)/(float)steps;
                    int count=0;
                    while(shown!=target) {
                        if(++count>20) throw new AssertionError("Animation stalled");
                        float next=Clockwork.advance(shown,target,span);
                        float travel=(next-shown)*span;
                        if(travel*(target-shown)<=0 || Math.abs(travel)>Math.abs(target-shown)*span+.0001f)
                            throw new AssertionError("Wrong direction or overshoot");
                        for(int side:new int[]{-1,1}) {
                            float move=Clockwork.rackTravel(side,next*span)-Clockwork.rackTravel(side,shown*span);
                            float arc=Clockwork.RADIUS*(Clockwork.angle(next*span)-Clockwork.angle(shown*span));
                            if(side*travel*move<=0) throw new AssertionError("Racks must move oppositely");
                            if(Math.abs(move)>=Clockwork.PITCH/2) throw new AssertionError("Tooth aliasing");
                            if(Math.abs(move+travel-side*arc)>.0001f) throw new AssertionError("Slipping contact");
                        }
                        shown=next;
                        frames++;
                    }
                }
            }
        }
        System.out.println("PASS: "+frames+" frames of opposed travel, no slip or skipped teeth");
    }
}
