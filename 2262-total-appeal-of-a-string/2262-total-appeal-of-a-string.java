class Solution {
    public long appealSum(String s) {
        int n = s.length();
        int[] last = new int['z' + 1];

        long total = 0L;
        int cur = 0;

        for (int i = 0; i < n; i++) {
            int c = s.charAt(i);
            int pos = i + 1;
            cur += pos - last[c];
            last[c] = pos;
            total += cur;
        }

        return total;
    }
}