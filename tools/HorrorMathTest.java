import com.hollowbend.HorrorMath;

/** Plain-Java logic test for HorrorMath. Run without Minecraft on the classpath. */
public class HorrorMathTest {
    static int failures = 0;

    static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS " : "FAIL ") + name);
        if (!ok) failures++;
    }

    public static void main(String[] args) {
        // Phase boundaries
        check("phase 0 at 0 ticks", HorrorMath.phaseFor(0) == 0);
        check("phase 0 just before 10 min", HorrorMath.phaseFor(HorrorMath.TICKS_PER_PHASE - 1) == 0);
        check("phase 1 at 10 min", HorrorMath.phaseFor(HorrorMath.TICKS_PER_PHASE) == 1);
        check("phase 4 at 40 min", HorrorMath.phaseFor(4 * HorrorMath.TICKS_PER_PHASE) == 4);
        check("phase capped at 4", HorrorMath.phaseFor(100 * HorrorMath.TICKS_PER_PHASE) == 4);

        // Clamp
        check("clamp below 0", HorrorMath.clamp(-5) == 0);
        check("clamp above max", HorrorMath.clamp(150) == HorrorMath.MAX_SANITY);
        check("clamp keeps middle", HorrorMath.clamp(42) == 42);

        // Drain: at phase 0 it drops once every 4 updates (ticks 5,10,15,20 -> one drop at 20)
        int s = 50;
        int drops = 0;
        for (int t = 5; t <= 100; t += 5) {
            int next = HorrorMath.drain(s, t, 0);
            if (next != s) drops++;
            s = next;
        }
        check("phase 0 drains 5 times over 20 updates (100 ticks)", drops == 5);

        // Drain at phase 3 is more frequent than phase 0
        int fast = 50, slow = 50;
        for (int t = 5; t <= 100; t += 5) {
            fast = HorrorMath.drain(fast, t, 3);
            slow = HorrorMath.drain(slow, t, 0);
        }
        check("phase 3 drains faster than phase 0", fast < slow);

        // Regen: +1 exactly at multiples of 40
        check("regen at 40 ticks", HorrorMath.regenerate(10, 40) == 11);
        check("no regen at 35 ticks", HorrorMath.regenerate(10, 35) == 10);

        // Sanity never leaves range over a long simulated sequence
        int sim = 100;
        boolean inRange = true;
        for (int t = 5; t <= 20 * 60 * 60; t += 5) {
            int phase = HorrorMath.phaseFor(t);
            sim = HorrorMath.clamp(HorrorMath.drain(sim, t, phase));
            sim = HorrorMath.clamp(HorrorMath.regenerate(sim, t));
            if (sim < 0 || sim > HorrorMath.MAX_SANITY) inRange = false;
        }
        check("sanity stays within 0..100 over one hour", inRange);

        System.out.println(failures == 0 ? "ALL PASSED" : failures + " FAILED");
        System.exit(failures == 0 ? 0 : 1);
    }
}
