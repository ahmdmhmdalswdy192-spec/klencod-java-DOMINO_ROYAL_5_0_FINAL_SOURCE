import com.minhaj.app.DominoTableEngine;

public class DominoTableEngineSmokeTest {
    public static void main(String[] args) {
        for (int mode = 2; mode <= 4; mode++) {
            for (int seed = 0; seed < 300; seed++) {
                DominoTableEngine g = new DominoTableEngine(mode, DominoTableEngine.ROYAL, seed);
                int total = 0, highestDouble = -1, starter = -1;
                for (int s = 0; s < mode; s++) {
                    total += g.getHandSize(s);
                    for (DominoTableEngine.Tile t : g.viewFor(s).ownHand) {
                        if (t.a == t.b && t.a > highestDouble) { highestDouble = t.a; starter = s; }
                    }
                }
                if (total != mode * 7 || g.getStockCount() != 28 - mode * 7) throw new AssertionError("deal");
                if (highestDouble >= 0 && g.getCurrentSeat() != starter) throw new AssertionError("highest-double starter");
                int guard = 0;
                while (g.getPhase() == DominoTableEngine.Phase.PLAYING && guard++ < 2000) {
                    int s = g.getCurrentSeat();
                    if (g.hasMove(s)) {
                        DominoTableEngine.Move m = g.chooseAiMove(s);
                        if (m == null || !g.play(s, m.index, m.left)) throw new AssertionError("illegal AI move");
                    } else if (g.getStockCount() > 0) {
                        if (g.draw(s) == null) throw new AssertionError("draw failed");
                    } else if (!g.pass(s)) {
                        throw new AssertionError("pass failed");
                    }
                }
                if (guard >= 2000) throw new AssertionError("loop");
                if (g.getPhase() != DominoTableEngine.Phase.ROUND_OVER) throw new AssertionError("round not finished");
            }
        }
        System.out.println("PASS: 900 seeded rounds, deal sizes, starter rule, legal AI moves and round completion");
    }
}
