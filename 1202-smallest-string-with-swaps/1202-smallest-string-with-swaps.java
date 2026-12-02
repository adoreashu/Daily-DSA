import java.util.List;

class Solution {
    public String smallestStringWithSwaps(String s, List<List<Integer>> pairs) {
        int n = s.length();
        if (n <= 1 || pairs.isEmpty()) return s;

        int[] parent = new int[n];
        int merges = 0;

        for (List<Integer> pair : pairs) {
            int u = pair.get(0);
            int v = pair.get(1);
            if (u == v) continue;

            int ru = find(parent, u);
            int rv = find(parent, v);
            if (ru == rv) continue;

            if (parent[ru] > parent[rv]) {
                int tmp = ru;
                ru = rv;
                rv = tmp;
            }
            parent[ru] += parent[rv] - 1;
            parent[rv] = ru + 1;
            merges++;
        }

        if (merges == 0) return s;

        char[] chars = s.toCharArray();
        int[] count = new int[26];

        if (merges == n - 1) {
            int mask = 0;
            for (char ch : chars) {
                int c = ch - 'a';
                count[c]++;
                mask |= 1 << c;
            }
            int idx = 0;
            while (mask != 0) {
                int c = Integer.numberOfTrailingZeros(mask);
                mask &= mask - 1;
                char ch = (char) ('a' + c);
                for (int f = count[c]; f > 0; f--) {
                    chars[idx++] = ch;
                }
            }
            return new String(chars);
        }

        int[] head = new int[n];
        int[] next = new int[n];
        for (int i = n - 1; i >= 0; i--) {
            int p = parent[i];
            if (p == 0) continue;
            int r = (p < 0) ? i : find(parent, i);
            next[i] = head[r];
            head[r] = i + 1;
        }

        for (int r = 0; r < n; r++) {
            int h = head[r];
            if (h == 0) continue;

            if (parent[r] == -1) {
                int i1 = h - 1;
                int i2 = next[i1] - 1;
                if (chars[i1] > chars[i2]) {
                    char tmp = chars[i1];
                    chars[i1] = chars[i2];
                    chars[i2] = tmp;
                }
                continue;
            }

            int mask = 0;
            for (int cur = h; cur != 0; cur = next[cur - 1]) {
                int c = chars[cur - 1] - 'a';
                count[c]++;
                mask |= 1 << c;
            }

            int cur = h;
            while (mask != 0) {
                int c = Integer.numberOfTrailingZeros(mask);
                mask &= mask - 1;
                char ch = (char) ('a' + c);
                int freq = count[c];
                count[c] = 0;
                while (freq-- > 0) {
                    chars[cur - 1] = ch;
                    cur = next[cur - 1];
                }
            }
        }

        return new String(chars);
    }

    private int find(int[] parent, int x) {
        while (parent[x] > 0) {
            int p = parent[x] - 1;
            if (parent[p] > 0) {
                parent[x] = parent[p];
                x = parent[p] - 1;
            } else {
                return p;
            }
        }
        return x;
    }
}