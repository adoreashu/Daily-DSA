import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

class Solution {
    public List<Integer> toggleLightBulbs(List<Integer> bulbs) {
        long lo = 0L;
        long hi = 0L;

        for (int i = 0, n = bulbs.size(); i < n; i++) {
            int b = bulbs.get(i);
            long bit = 1L << b;
            long mask = (b - 64) >> 31;
            lo ^= bit & mask;
            hi ^= bit & ~mask;
        }

        int count = Long.bitCount(lo) + Long.bitCount(hi);
        if (count == 0) {
            return Collections.emptyList();
        }

        List<Integer> res = new ArrayList<>(count);
        while (lo != 0L) {
            res.add(Long.numberOfTrailingZeros(lo));
            lo &= lo - 1;
        }
        while (hi != 0L) {
            res.add(Long.numberOfTrailingZeros(hi) + 64);
            hi &= hi - 1;
        }

        return res;
    }
}