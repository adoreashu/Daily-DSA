import java.util.Arrays;

class Solution {
    public int[][] findFarmland(int[][] land) {
        int m = land.length;
        int n = land[0].length;

        int[] skipTo = new int[n];
        int[][] res = null;
        int count = 0;
        int cap = 0;

        for (int r = 0; r < m; r++) {
            int[] row = land[r];
            int[] prevRow = (r > 0) ? land[r - 1] : null;
            int c = 0;

            while (c < n) {
                if (row[c] == 0) {
                    c++;
                } else if (prevRow != null && prevRow[c] == 1) {
                    c = skipTo[c];
                } else {
                    int c2 = c;
                    while (c2 + 1 < n && row[c2 + 1] == 1) {
                        c2++;
                    }
                    int r2 = r;
                    while (r2 + 1 < m && land[r2 + 1][c] == 1) {
                        r2++;
                    }

                    if (count == cap) {
                        cap = (cap == 0) ? 16 : (cap << 1);
                        res = (res == null) ? new int[cap][] : Arrays.copyOf(res, cap);
                    }
                    res[count++] = new int[]{r, c, r2, c2};

                    int next = c2 + 2;
                    skipTo[c] = next;
                    c = next;
                }
            }
        }

        if (count == 0) return new int[0][0];
        return (count == cap) ? res : Arrays.copyOf(res, count);
    }
}