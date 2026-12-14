class Solution {
    public int countPyramids(int[][] grid) {
        int m = grid.length;
        int n = grid[0].length;
        if (m < 2 || n < 3) return 0;

        int[] dp = new int[n];

        return countDirection(grid, dp, m - 1, -1, m, n)
             + countDirection(grid, dp, 0, 1, m, n);
    }

    private int countDirection(int[][] grid, int[] dp, int firstRow, int step, int m, int n) {
        System.arraycopy(grid[firstRow], 0, dp, 0, n);
        int total = 0;
        int lastCol = n - 1;

        for (int r = firstRow + step; r >= 0 && r < m; r += step) {
            int[] row = grid[r];
            int left = dp[0];
            int mid = dp[1];
            dp[0] = row[0];

            for (int c = 1; c < lastCol; c++) {
                int right = dp[c + 1];
                int minH = Math.min(mid, Math.min(left, right));
                int mask = -row[c];
                dp[c] = (minH + 1) & mask;
                total += minH & mask;

                left = mid;
                mid = right;
            }

            dp[lastCol] = row[lastCol];
        }

        return total;
    }
}