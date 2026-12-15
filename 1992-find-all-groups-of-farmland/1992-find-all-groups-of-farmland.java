import java.util.Arrays;

class Solution {
    public int[][] findFarmland(int[][] land) {
        int m = land.length;
        int n = land[0].length;

        int[] skip = new int[n];
        int[][] res = new int[16][];
        int count = 0;

        for (int r = 0; r < m; r++) {
            int[] row = land[r];
            for (int c = 0; c < n; ) {
                if (row[c] == 0) {
                    c++;
                    continue;
                }

                int s = skip[c];
                if (r < (s >>> 16)) {
                    c = s & 0xFFFF;
                    continue;
                }

                int c2 = c + 1;
                while (c2 < n && row[c2] == 1) {
                    c2++;
                }
                c2--;

                int r2 = r + 1;
                while (r2 < m && land[r2][c] == 1) {
                    r2++;
                }
                r2--;

                int nextC = c2 + 2;
                if (r2 > r) {
                    skip[c] = ((r2 + 1) << 16) | nextC;
                }

                if (count == res.length) {
                    res = Arrays.copyOf(res, count << 1);
                }
                res[count++] = new int[]{r, c, r2, c2};
                c = nextC;
            }
        }

        if (count == 0) return new int[0][0];
        return count == res.length ? res : Arrays.copyOf(res, count);
    }
}