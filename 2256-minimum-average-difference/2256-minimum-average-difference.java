class Solution {
    public int minimumAverageDifference(int[] nums) {
        int n = nums.length;
        if (n == 1) return 0;

        long totalSum = 0;
        for (int num : nums) {
            totalSum += num;
        }
        if (totalSum == 0) return 0;

        long leftSum = nums[0];
        int rightAvg = (int) ((totalSum - leftSum) / (n - 1));
        int minDiff = nums[0] - rightAvg;
        if (minDiff < 0) minDiff = -minDiff;
        if (minDiff == 0) return 0;

        int minIdx = 0;
        long tk = totalSum;

        for (int i = 1, last = n - 1; i < last; i++) {
            leftSum += nums[i];
            tk += totalSum;
            int k = i + 1;

            long diffScaled = leftSum * n - tk;
            if (diffScaled < 0) diffScaled = -diffScaled;

            if (diffScaled < (long) minDiff * k * (n - k)) {
                int diff = (int) (leftSum / k) - (int) ((totalSum - leftSum) / (n - k));
                if (diff < 0) diff = -diff;
                if (diff < minDiff) {
                    if (diff == 0) return i;
                    minDiff = diff;
                    minIdx = i;
                }
            }
        }

        int lastDiff = (int) (totalSum / n);
        return lastDiff < minDiff ? n - 1 : minIdx;
    }
}