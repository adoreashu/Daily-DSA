class Solution {
    public int longestArithmetic(int[] nums) {
        int n = nums.length;
        if (n <= 3) return n;

        int m = n - 1;
        int ans = 3;

        int r1End = -2, r1Val = 0, r1Len = 0;
        int r2End = -2, r2Val = 0, r2Len = 0;
        int r3End = -2, r3Val = 0, r3Len = 0;

        int i = 0;
        int prev = nums[0];
        int curr = nums[1];

        while (i < m) {
            int start = i;
            int val = curr - prev;
            prev = curr;
            i++;

            while (i < m) {
                curr = nums[i + 1];
                if (curr - prev != val) break;
                prev = curr;
                i++;
            }

            int end = i - 1;
            int len = i - start;

            if (len == m) return n;

            int cand = len + 2;

            if (start >= 2 && nums[start] - nums[start - 2] == (val << 1)) {
                int leftCand = (r3End == start - 3 && r3Val == val)
                        ? (r3Len + len + 3)
                        : (len + 3);
                if (leftCand > cand) cand = leftCand;
            }

            if (end + 3 < n && nums[end + 3] - nums[end + 1] == (val << 1)) {
                int rightCand = len + 3;
                if (rightCand > cand) cand = rightCand;
            }

            if (cand > ans) {
                ans = cand;
                if (ans == n) return n;
            }

            r3End = r2End; r3Val = r2Val; r3Len = r2Len;
            r2End = r1End; r2Val = r1Val; r2Len = r1Len;
            r1End = end;   r1Val = val;   r1Len = len;
        }

        return ans;
    }
}