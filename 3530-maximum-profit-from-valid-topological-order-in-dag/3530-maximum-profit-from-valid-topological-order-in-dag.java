import java.util.Arrays;

class Solution {
    public int maxProfit(int n, int[][] edges, int[] score) {
        if (n == 1) return score[0];

        if (edges.length == 0) {
            int[] sorted = score.clone();
            Arrays.sort(sorted);
            int total = 0;
            for (int i = 0; i < n; i++) {
                total += sorted[i] * (i + 1);
            }
            return total;
        }

        int[] pre = new int[n];
        int[] out = new int[n];
        for (int[] e : edges) {
            int u = e[0], v = e[1];
            pre[v] |= (1 << u);
            out[u] |= (1 << v);
        }

        int[] inDeg = new int[n];
        int[] topo = new int[n];
        int qHead = 0, qTail = 0;
        for (int i = 0; i < n; i++) {
            int deg = Integer.bitCount(pre[i]);
            inDeg[i] = deg;
            if (deg == 0) topo[qTail++] = i;
        }
        while (qHead < qTail) {
            int u = topo[qHead++];
            for (int outs = out[u]; outs != 0; outs &= outs - 1) {
                int v = Integer.numberOfTrailingZeros(outs);
                if (--inDeg[v] == 0) topo[qTail++] = v;
            }
        }

        int[] anc = new int[n];
        for (int i = 0; i < n; i++) {
            int u = topo[i];
            int a = anc[u] | (1 << u);
            for (int outs = out[u]; outs != 0; outs &= outs - 1) {
                anc[Integer.numberOfTrailingZeros(outs)] |= a;
            }
        }

        int[] desc = new int[n];
        for (int i = n - 1; i >= 0; i--) {
            int u = topo[i];
            int d = desc[u] | (1 << u);
            for (int pres = pre[u]; pres != 0; pres &= pres - 1) {
                desc[Integer.numberOfTrailingZeros(pres)] |= d;
            }
        }

        int[] group = inDeg;
        int visited = 0;
        for (int i = 0; i < n; i++) {
            if ((visited & (1 << i)) != 0) continue;
            int ai = anc[i], di = desc[i];
            int gSize = 0;
            group[gSize++] = i;
            visited |= (1 << i);

            for (int j = i + 1; j < n; j++) {
                if ((visited & (1 << j)) == 0 && anc[j] == ai && desc[j] == di) {
                    group[gSize++] = j;
                    visited |= (1 << j);
                }
            }

            if (gSize > 1) {
                for (int a = 1; a < gSize; a++) {
                    int node = group[a];
                    int sc = score[node];
                    int b = a - 1;
                    while (b >= 0 && score[group[b]] > sc) {
                        group[b + 1] = group[b];
                        b--;
                    }
                    group[b + 1] = node;
                }
                for (int a = 0; a < gSize - 1; a++) {
                    int u = group[a], v = group[a + 1];
                    pre[v] |= (1 << u);
                    out[u] |= (1 << v);
                }
            }
        }

        int initAvail = 0;
        for (int i = 0; i < n; i++) {
            if (pre[i] == 0) initAvail |= (1 << i);
        }

        int[] curMasks = {0};
        int[] curVals = {0};
        int[] curAvails = {initAvail};
        int curSize = 1;

        int[] nextMasks = null;
        int[] nextVals = null;
        int[] nextAvails = null;

        long[] table = null;
        int tableCap = 0;
        int tableMask = 0;
        int tableShift = 0;

        for (int pos = 1; pos < n; pos++) {
            if (curSize == 1) {
                int avail = curAvails[0];
                if ((avail & (avail - 1)) == 0) {
                    int v = Integer.numberOfTrailingZeros(avail);
                    int nextMask = curMasks[0] | avail;
                    curMasks[0] = nextMask;
                    curVals[0] += pos * score[v];

                    int na = 0;
                    for (int outs = out[v]; outs != 0; outs &= outs - 1) {
                        int w = Integer.numberOfTrailingZeros(outs);
                        if ((nextMask & pre[w]) == pre[w]) {
                            na |= (1 << w);
                        }
                    }
                    curAvails[0] = na;
                    continue;
                }
            }

            if (table == null) {
                tableCap = 64;
                tableMask = 63;
                tableShift = 26;
                table = new long[tableCap];
                nextMasks = new int[32];
                nextVals = new int[32];
                nextAvails = new int[32];
            }

            int nextSize = 0;
            for (int i = 0; i < curSize; i++) {
                int mask = curMasks[i];
                int val = curVals[i];
                int avail = curAvails[i];

                for (int rem = avail; rem != 0; rem &= rem - 1) {
                    int v = Integer.numberOfTrailingZeros(rem);
                    int bit = 1 << v;
                    int nextMask = mask | bit;
                    int nextVal = val + pos * score[v];

                    int slot = (nextMask * 0x9E3779B9) >>> tableShift;
                    while (true) {
                        long entry = table[slot];
                        if (entry == 0L) {
                            int idx = nextSize++;
                            if (idx == nextMasks.length) {
                                int newLen = Math.max(32, nextMasks.length << 1);
                                nextMasks = Arrays.copyOf(nextMasks, newLen);
                                nextVals = Arrays.copyOf(nextVals, newLen);
                                nextAvails = Arrays.copyOf(nextAvails, newLen);
                            }
                            nextMasks[idx] = nextMask;
                            nextVals[idx] = nextVal;

                            int na = avail ^ bit;
                            for (int outs = out[v]; outs != 0; outs &= outs - 1) {
                                int w = Integer.numberOfTrailingZeros(outs);
                                if ((nextMask & pre[w]) == pre[w]) {
                                    na |= (1 << w);
                                }
                            }
                            nextAvails[idx] = na;
                            table[slot] = ((long) nextMask << 32) | idx;

                            if ((nextSize << 1) >= tableCap) {
                                tableCap <<= 1;
                                tableMask = tableCap - 1;
                                tableShift--;
                                table = new long[tableCap];
                                for (int j = 0; j < nextSize; j++) {
                                    int m = nextMasks[j];
                                    int s = (m * 0x9E3779B9) >>> tableShift;
                                    while (table[s] != 0L) {
                                        s = (s + 1) & tableMask;
                                    }
                                    table[s] = ((long) m << 32) | j;
                                }
                            }
                            break;
                        }
                        if ((int) (entry >>> 32) == nextMask) {
                            int idx = (int) entry;
                            if (nextVal > nextVals[idx]) {
                                nextVals[idx] = nextVal;
                            }
                            break;
                        }
                        slot = (slot + 1) & tableMask;
                    }
                }
            }

            int[] tmpM = curMasks; curMasks = nextMasks; nextMasks = tmpM;
            int[] tmpV = curVals; curVals = nextVals; nextVals = tmpV;
            int[] tmpA = curAvails; curAvails = nextAvails; nextAvails = tmpA;
            curSize = nextSize;

            if (pos < n - 1) {
                Arrays.fill(table, 0L);
            }
        }

        int best = 0;
        for (int i = 0; i < curSize; i++) {
            int v = Integer.numberOfTrailingZeros(curAvails[i]);
            int cand = curVals[i] + n * score[v];
            if (cand > best) best = cand;
        }
        return best;
    }
}