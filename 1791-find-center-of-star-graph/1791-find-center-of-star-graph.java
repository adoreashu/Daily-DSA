class Solution {
    public int findCenter(int[][] edges) {
        int[] e0 = edges[0];
        int[] e1 = edges[1];

        int a = e0[0];
        int d1 = a ^ e1[0];
        int d2 = a ^ e1[1];
        int mask = ((d1 | -d1) & (d2 | -d2)) >> 31;
        return a ^ ((a ^ e0[1]) & mask);
    }
}