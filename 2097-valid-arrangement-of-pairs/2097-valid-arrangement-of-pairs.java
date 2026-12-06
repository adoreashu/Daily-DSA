class Solution {
    public int[][] validArrangement(int[][] pairs) {
        int m = pairs.length;
        if (m <= 1) return pairs;

        int bits = 33 - Integer.numberOfLeadingZeros(m);
        int cap = 1 << bits;
        int mask = cap - 1;
        int shift = 32 - bits;

        long[] table = new long[cap];
        int[] head = new int[m + 1];
        int[] deg = new int[m + 1];
        int[] to = new int[m + 1];
        int[] next = new int[m + 1];

        int vCount = 0;

        for (int i = 0; i < m; i++) {
            int[] pair = pairs[i];
            int uVal = pair[0];
            int vVal = pair[1];

            int uKey = uVal + 1;
            int uSlot = ((uVal ^ (uVal >>> 16)) * 0x9E3779B9) >>> shift;
            int uId;
            while (true) {
                long entry = table[uSlot];
                if (entry == 0L) {
                    uId = vCount++;
                    table[uSlot] = ((long) uKey << 32) | uId;
                    break;
                }
                if ((int) (entry >>> 32) == uKey) {
                    uId = (int) entry;
                    break;
                }
                uSlot = (uSlot + 1) & mask;
            }

            int vKey = vVal + 1;
            int vSlot = ((vVal ^ (vVal >>> 16)) * 0x9E3779B9) >>> shift;
            int vId;
            while (true) {
                long entry = table[vSlot];
                if (entry == 0L) {
                    vId = vCount++;
                    table[vSlot] = ((long) vKey << 32) | vId;
                    break;
                }
                if ((int) (entry >>> 32) == vKey) {
                    vId = (int) entry;
                    break;
                }
                vSlot = (vSlot + 1) & mask;
            }

            int e = i + 1;
            to[e] = vId;
            next[e] = head[uId];
            head[uId] = e;
            deg[uId]++;
            deg[vId]--;
        }

        int start = 0;
        for (int i = 0; i < vCount; i++) {
            if (deg[i] == 1) {
                start = i;
                break;
            }
        }

        int[] nodeStack = deg;
        int[] edgeStack = new int[m + 1];
        int[][] ans = new int[m][];

        int top = 0;
        nodeStack[0] = start;
        int ansIdx = m - 1;

        while (true) {
            int u = nodeStack[top];
            int e = head[u];
            if (e != 0) {
                head[u] = next[e];
                nodeStack[++top] = to[e];
                edgeStack[top] = e;
            } else {
                if (top == 0) break;
                ans[ansIdx--] = pairs[edgeStack[top--] - 1];
            }
        }

        return ans;
    }
}