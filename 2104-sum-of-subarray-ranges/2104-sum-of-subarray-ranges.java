class Solution {
    public long subArrayRanges(int[] nums) {
        int n = nums.length;
        if (n <= 1) return 0L;

        int[] stack = new int[n + 1];
        stack[0] = -1;
        long ans = 0L;

        int top = 0;
        for (int i = 0; i < n; i++) {
            int cur = nums[i];
            while (top > 0) {
                int mid = stack[top];
                int val = nums[mid];
                if (val > cur) break;
                top--;
                ans += (long) val * (mid - stack[top]) * (i - mid);
            }
            stack[++top] = i;
        }
        while (top > 0) {
            int mid = stack[top--];
            ans += (long) nums[mid] * (mid - stack[top]) * (n - mid);
        }

        for (int i = 0; i < n; i++) {
            int cur = nums[i];
            while (top > 0) {
                int mid = stack[top];
                int val = nums[mid];
                if (val < cur) break;
                top--;
                ans -= (long) val * (mid - stack[top]) * (i - mid);
            }
            stack[++top] = i;
        }
        while (top > 0) {
            int mid = stack[top--];
            ans -= (long) nums[mid] * (mid - stack[top]) * (n - mid);
        }

        return ans;
    }
}