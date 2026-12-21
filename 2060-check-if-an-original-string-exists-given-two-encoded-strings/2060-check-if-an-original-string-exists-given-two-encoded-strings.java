class Solution {
    private char[] a, b;
    private int n1, n2;
    private int[] min1, max1, min2, max2;
    private long[] visited;
    private int strideJ, span, negLimit;

    public boolean possiblyEquals(String s1, String s2) {
        int start1 = 0, end1 = s1.length();
        int start2 = 0, end2 = s2.length();

        while (start1 < end1 && start2 < end2) {
            char c1 = s1.charAt(start1), c2 = s2.charAt(start2);
            if (c1 <= '9' || c2 <= '9') break;
            if (c1 != c2) return false;
            start1++;
            start2++;
        }
        while (end1 > start1 && end2 > start2) {
            char c1 = s1.charAt(end1 - 1), c2 = s2.charAt(end2 - 1);
            if (c1 <= '9' || c2 <= '9') break;
            if (c1 != c2) return false;
            end1--;
            end2--;
        }

        n1 = end1 - start1;
        n2 = end2 - start2;
        if (n1 == 0 && n2 == 0) return true;
        if (n1 == 0 || n2 == 0) return false;

        a = new char[n1];
        b = new char[n2];
        s1.getChars(start1, end1, a, 0);
        s2.getChars(start2, end2, b, 0);

        min1 = new int[n1 + 1];
        max1 = new int[n1 + 1];
        int maxNum1 = buildBounds(a, n1, min1, max1);

        min2 = new int[n2 + 1];
        max2 = new int[n2 + 1];
        int maxNum2 = buildBounds(b, n2, min2, max2);

        if (max1[0] < min2[0] || min1[0] > max2[0]) return false;

        int posLimit = Math.min(maxNum1, max2[0]);
        negLimit = Math.min(maxNum2, max1[0]);
        span = posLimit + negLimit + 1;
        strideJ = n2 + 1;

        int totalBits = (n1 + 1) * strideJ * span;
        visited = new long[(totalBits + 63) >>> 6];

        return dfs(0, 0, 0);
    }

    private int buildBounds(char[] s, int n, int[] minLen, int[] maxLen) {
        int maxNum = 0;
        for (int i = n - 1; i >= 0; i--) {
            char ch = s[i];
            if (ch > '9') {
                minLen[i] = minLen[i + 1] + 1;
                maxLen[i] = maxLen[i + 1] + 1;
            } else {
                minLen[i] = minLen[i + 1] + (ch - '0');
                int num = ch - '0';
                int k = i + 1;
                while (k < n && s[k] <= '9') {
                    num = num * 10 + (s[k] - '0');
                    k++;
                }
                maxLen[i] = num + maxLen[k];
                if (num > maxNum) maxNum = num;
            }
        }
        return maxNum;
    }

    private boolean dfs(int i, int j, int diff) {
        while (true) {
            if (diff == 0) {
                if (i == n1 && j == n2) return true;
                if (i == n1 || j == n2) return false;
                char ca = a[i], cb = b[j];
                if (ca > '9' && cb > '9') {
                    if (ca != cb) return false;
                    i++;
                    j++;
                } else {
                    break;
                }
            } else if (diff > 0) {
                if (j == n2) return false;
                if (b[j] > '9') {
                    j++;
                    diff--;
                } else {
                    break;
                }
            } else {
                if (i == n1) return false;
                if (a[i] > '9') {
                    i++;
                    diff++;
                } else {
                    break;
                }
            }
        }

        int bitIdx = (i * strideJ + j) * span + (diff + negLimit);
        int word = bitIdx >>> 6;
        long mask = 1L << bitIdx;
        if ((visited[word] & mask) != 0L) {
            return false;
        }
        visited[word] |= mask;

        if (diff <= 0 && i < n1 && a[i] <= '9') {
            int num = 0;
            for (int k = i; k < n1 && a[k] <= '9'; k++) {
                num = num * 10 + (a[k] - '0');
                int nd = diff + num;
                if (nd + max1[k + 1] >= min2[j] && nd + min1[k + 1] <= max2[j]) {
                    if (dfs(k + 1, j, nd)) return true;
                }
            }
        } else {
            int num = 0;
            for (int k = j; k < n2 && b[k] <= '9'; k++) {
                num = num * 10 + (b[k] - '0');
                int nd = diff - num;
                if (nd + max1[i] >= min2[k + 1] && nd + min1[i] <= max2[k + 1]) {
                    if (dfs(i, k + 1, nd)) return true;
                }
            }
        }

        return false;
    }
}