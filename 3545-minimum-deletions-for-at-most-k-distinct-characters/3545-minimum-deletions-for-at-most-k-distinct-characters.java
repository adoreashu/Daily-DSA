class Solution {
    public int minDeletion(String s, int k) {
        int n = s.length();
        if (n <= k) return 0;

        int[] freq = new int[26];
        int mask = 0;
        for (int i = 0; i < n; i++) {
            int c = s.charAt(i) - 'a';
            freq[c]++;
            mask |= 1 << c;
        }

        int distinct = Integer.bitCount(mask);
        if (distinct <= k) return 0;

        int[] countOfFreq = new int[n + 1];
        while (mask != 0) {
            int c = Integer.numberOfTrailingZeros(mask);
            mask &= mask - 1;
            countOfFreq[freq[c]]++;
        }

        int need = distinct - k;
        int deletions = 0;
        for (int f = 1; need > 0; f++) {
            int take = Math.min(countOfFreq[f], need);
            deletions += take * f;
            need -= take;
        }

        return deletions;
    }
}