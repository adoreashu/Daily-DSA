import java.util.List;

class Solution {
    public int[] sortItems(int n, int m, int[] group, List<List<Integer>> beforeItems) {
        int totalGroups = m;
        int totalEdges = 0;

        int[] groupMemberHead = new int[m];
        int[] groupMemberNext = new int[n];
        int[] groupSize = new int[m];
        int[] virtualItem = new int[n];

        for (int i = 0; i < n; i++) {
            int g = group[i];
            if (g == -1) {
                virtualItem[totalGroups - m] = i;
                group[i] = totalGroups++;
            } else {
                groupMemberNext[i] = groupMemberHead[g];
                groupMemberHead[g] = i + 1;
                groupSize[g]++;
            }
            totalEdges += beforeItems.get(i).size();
        }

        int[] ans = new int[n];

        if (totalEdges == 0) {
            int idx = 0;
            for (int g = 0; g < m; g++) {
                for (int cur = groupMemberHead[g]; cur != 0; cur = groupMemberNext[cur - 1]) {
                    ans[idx++] = cur - 1;
                }
            }
            for (int i = 0, limit = totalGroups - m; i < limit; i++) {
                ans[idx++] = virtualItem[i];
            }
            return ans;
        }

        int[] edgeTo = new int[totalEdges + 1];
        int[] edgeNext = new int[totalEdges + 1];
        int edgePtr = 1;

        int[] itemHead = new int[n];
        int[] itemInDeg = new int[n];
        int[] groupHead = new int[totalGroups];
        int[] groupInDeg = new int[totalGroups];

        for (int i = 0; i < n; i++) {
            List<Integer> before = beforeItems.get(i);
            int len = before.size();
            if (len == 0) continue;

            int gi = group[i];
            for (int j = 0; j < len; j++) {
                int prev = before.get(j);
                int gp = group[prev];
                if (gp == gi) {
                    edgeTo[edgePtr] = i;
                    edgeNext[edgePtr] = itemHead[prev];
                    itemHead[prev] = edgePtr++;
                    itemInDeg[i]++;
                } else {
                    edgeTo[edgePtr] = gi;
                    edgeNext[edgePtr] = groupHead[gp];
                    groupHead[gp] = edgePtr++;
                    groupInDeg[gi]++;
                }
            }
        }

        int[] groupQueue = new int[n];
        int qHead = 0, qTail = 0;

        for (int g = 0; g < m; g++) {
            if (groupSize[g] > 0 && groupInDeg[g] == 0) {
                groupQueue[qTail++] = g;
            }
        }
        for (int g = m; g < totalGroups; g++) {
            if (groupInDeg[g] == 0) {
                groupQueue[qTail++] = g;
            }
        }

        int ansIdx = 0;
        while (qHead < qTail) {
            int g = groupQueue[qHead++];

            if (g >= m) {
                ans[ansIdx++] = virtualItem[g - m];
            } else {
                int sz = groupSize[g];
                if (sz == 1) {
                    ans[ansIdx++] = groupMemberHead[g] - 1;
                } else {
                    int start = ansIdx;
                    for (int cur = groupMemberHead[g]; cur != 0; cur = groupMemberNext[cur - 1]) {
                        int item = cur - 1;
                        if (itemInDeg[item] == 0) {
                            ans[ansIdx++] = item;
                        }
                    }

                    for (int read = start; read < ansIdx; read++) {
                        int u = ans[read];
                        for (int e = itemHead[u]; e != 0; e = edgeNext[e]) {
                            int v = edgeTo[e];
                            if (--itemInDeg[v] == 0) {
                                ans[ansIdx++] = v;
                            }
                        }
                    }

                    if (ansIdx - start != sz) {
                        return new int[0];
                    }
                }
            }

            for (int e = groupHead[g]; e != 0; e = edgeNext[e]) {
                int nextG = edgeTo[e];
                if (--groupInDeg[nextG] == 0) {
                    groupQueue[qTail++] = nextG;
                }
            }
        }

        return (ansIdx == n) ? ans : new int[0];
    }
}