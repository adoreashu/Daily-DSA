class Solution {
    public String kthDistinct(String[] arr, int k) {
        int n = arr.length;
        if (n == 1) return k == 1 ? arr[0] : "";

        int bits = 33 - Integer.numberOfLeadingZeros(n - 1);
        int cap = 1 << bits;
        int mask = cap - 1;
        int shift = 32 - bits;

        int[] table = new int[cap];
        int[] order = new int[n];
        int uniqueCount = 0;
        int distinctCount = 0;

        for (int i = 0; i < n; i++) {
            String s = arr[i];
            int key = s.charAt(0) & 31;
            for (int j = 1, len = s.length(); j < len; j++) {
                key = (key << 5) | (s.charAt(j) & 31);
            }

            int slot = (key * 0x9E3779B9) >>> shift;
            while (true) {
                int cur = table[slot];
                if (cur == 0) {
                    table[slot] = key;
                    order[uniqueCount++] = (i << 11) | slot;
                    distinctCount++;
                    break;
                }
                if ((cur & 0x7FFFFFFF) == key) {
                    if (cur > 0) {
                        table[slot] = cur | 0x80000000;
                        distinctCount--;
                    }
                    break;
                }
                slot = (slot + 1) & mask;
            }
        }

        if (distinctCount < k) return "";
        if (distinctCount == n) return arr[k - 1];

        for (int i = 0; i < uniqueCount; i++) {
            int entry = order[i];
            if (table[entry & 0x7FF] > 0 && --k == 0) {
                return arr[entry >>> 11];
            }
        }

        return "";
    }
}