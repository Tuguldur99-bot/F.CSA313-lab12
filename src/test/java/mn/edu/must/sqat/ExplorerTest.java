package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static mn.edu.must.sqat.GumballMachine.State.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Мини bounded model checker: гүн 0..5 хүртэлх БҮХ event дарааллыг,
 * эхний бохь 0, 1, 3 тус бүрээр гүйцэтгэж I1, I2, I3 инвариантыг шалгана.
 * Гүнийг 0, 1, 2, ... гэж өсгөж хайдаг тул ЭХНИЙ олдсон зөрчил нь хамгийн богино.
 */
class ExplorerTest {

    static final String[] EVENTS = {"insertCoin", "ejectCoin", "turnCrank", "refill(2)"};
    static final int[] INITIAL = {0, 1, 3};
    static final int MAX_DEPTH = 5;

    static void apply(GumballMachine m, int e) {
        switch (e) {
            case 0: m.insertCoin(); break;
            case 1: m.ejectCoin();  break;
            case 2: m.turnCrank();  break;
            default: m.refill(2);   break;
        }
    }

    /** Зөрчигдсөн инвариантуудыг буцаана (хоосон бол бүгд биелсэн). */
    static String check(GumballMachine m) {
        StringBuilder sb = new StringBuilder();
        if (!(m.getGumballs() >= 0)) sb.append("I1 ");
        if ((m.getState() == SOLD_OUT) != (m.getGumballs() == 0)) sb.append("I2 ");
        if (m.hasCoin() != (m.getState() == READY)) sb.append("I3 ");
        return sb.toString().trim();
    }

    static String describe(int[] seq) {
        List<String> names = new ArrayList<>();
        for (int e : seq) names.add(EVENTS[e]);
        return names.toString();
    }

    @Test
    void allSequencesUpToDepth5_keepInvariants() {
        long total = 0, violations = 0;
        String firstCex = null;

        System.out.println("=== Bounded model checker ===");
        System.out.println("Events: " + String.join(", ", EVENTS)
                + "; initial gumballs: [0, 1, 3]; depth: 0.." + MAX_DEPTH);

        for (int depth = 0; depth <= MAX_DEPTH; depth++) {
            long levelTotal = 0, levelViolations = 0;
            long count = 1;
            for (int i = 0; i < depth; i++) count *= EVENTS.length;

            for (int initial : INITIAL) {
                for (long code = 0; code < count; code++) {
                    int[] seq = new int[depth];
                    long c = code;
                    for (int i = depth - 1; i >= 0; i--) {
                        seq[i] = (int) (c % EVENTS.length);
                        c /= EVENTS.length;
                    }
                    GumballMachine m = new GumballMachine(initial);
                    for (int e : seq) apply(m, e);

                    levelTotal++;
                    String broken = check(m);
                    if (!broken.isEmpty()) {
                        levelViolations++;
                        if (firstCex == null) {
                            firstCex = "initialGumballs=" + initial + ", sequence=" + describe(seq)
                                    + ", violated=" + broken
                                    + ", state=" + m.getState() + ", hasCoin=" + m.hasCoin()
                                    + ", gumballs=" + m.getGumballs();
                        }
                    }
                }
            }
            total += levelTotal;
            violations += levelViolations;
            System.out.println("Depth " + depth + ": checked=" + levelTotal
                    + ", violations=" + levelViolations);
        }

        System.out.println("Total sequences checked: " + total
                + " (including the empty sequence; non-empty: " + (total - INITIAL.length) + ")");
        System.out.println("Violating sequences: " + violations);
        if (firstCex != null) {
            System.out.println("Shortest counterexample: " + firstCex);
        } else {
            System.out.println("No violation found up to depth " + MAX_DEPTH + ".");
        }

        assertEquals(0, (int) violations,
                "Invariant violated. Shortest counterexample: " + firstCex);
    }
}
