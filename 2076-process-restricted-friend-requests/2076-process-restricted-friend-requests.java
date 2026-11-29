import java.util.Arrays;

class Solution {
    public boolean[] friendRequests(int n, int[][] restrictions, int[][] requests) {
        int q = requests.length;
        boolean[] ans = new boolean[q];

        if (restrictions.length == 0) {
            Arrays.fill(ans, true);
            return ans;
        }

        int[] slot = new int[n];
        int m = 0;
        for (int[] r : restrictions) {
            int x = r[0], y = r[1];
            if (slot[x] == 0) slot[x] = ++m;
            if (slot[y] == 0) slot[y] = ++m;
        }

        int words = (m + 63) >>> 6;
        long[] members = new long[m * words];
        long[] enemies = new long[m * words];

        for (int s = 0; s < m; s++) {
            members[s * words + (s >>> 6)] = 1L << s;
        }

        for (int[] r : restrictions) {
            int sx = slot[r[0]] - 1;
            int sy = slot[r[1]] - 1;
            enemies[sx * words + (sy >>> 6)] |= 1L << sy;
            enemies[sy * words + (sx >>> 6)] |= 1L << sx;
        }

        int[] parent = new int[n];
        Arrays.fill(parent, -1);

        for (int i = 0; i < q; i++) {
            int ru = find(parent, requests[i][0]);
            int rv = find(parent, requests[i][1]);

            if (ru == rv) {
                ans[i] = true;
                continue;
            }

            int su = slot[ru];
            int sv = slot[rv];

            if (su != 0 && sv != 0) {
                int offU = (su - 1) * words;
                int offV = (sv - 1) * words;
                boolean conflict = false;

                for (int w = 0; w < words; w++) {
                    if ((members[offU + w] & enemies[offV + w]) != 0L) {
                        conflict = true;
                        break;
                    }
                }
                if (conflict) continue;
            }

            if (parent[ru] > parent[rv]) {
                int tmp = ru; ru = rv; rv = tmp;
                tmp = su; su = sv; sv = tmp;
            }
            parent[ru] += parent[rv];
            parent[rv] = ru;

            if (su == 0) {
                slot[ru] = sv;
            } else if (sv != 0) {
                int offU = (su - 1) * words;
                int offV = (sv - 1) * words;
                for (int w = 0; w < words; w++) {
                    members[offU + w] |= members[offV + w];
                    enemies[offU + w] |= enemies[offV + w];
                }
            }

            ans[i] = true;
        }

        return ans;
    }

    private int find(int[] parent, int x) {
        while (parent[x] >= 0) {
            if (parent[parent[x]] >= 0) {
                parent[x] = parent[parent[x]];
            }
            x = parent[x];
        }
        return x;
    }
}