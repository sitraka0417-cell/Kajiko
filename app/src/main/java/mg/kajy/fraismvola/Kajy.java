package mg.kajy.fraismvola;

/** Kajy frais Airtel Money -> MVola (tsy miankina amin'ny Android). */
final class Kajy {
    /** {min, max, frais} */
    static final long[][] T = {
        {100, 5000, 65}, {5001, 10000, 150}, {10001, 25000, 250}, {25001, 50000, 500}
    };
    static final long MIN = T[0][0];
    static final long MAX = T[T.length - 1][1];
    static final long MIN_TOTAL = MIN + T[0][2];

    /** Montant lehibe indrindra azo alefa: {montant, tranche}, na null raha tsy ampy. */
    static long[] maxSend(long total) {
        long[] best = null;
        for (int i = 0; i < T.length; i++) {
            long a = Math.min(T[i][1], total - T[i][2]);
            if (a >= T[i][0] && (best == null || a > best[0])) best = new long[]{a, i};
        }
        return best;
    }

    /** Tranche misy ny montant, na -1. */
    static int tranche(long amount) {
        for (int i = 0; i < T.length; i++) {
            if (amount >= T[i][0] && amount <= T[i][1]) return i;
        }
        return -1;
    }

    static String fmt(long n) {
        String s = Long.toString(n);
        StringBuilder b = new StringBuilder(s);
        for (int i = s.length() - 3; i > 0; i -= 3) b.insert(i, ' ');
        return b.toString();
    }
}
