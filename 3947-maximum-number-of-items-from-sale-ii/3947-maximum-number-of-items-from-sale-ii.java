class Solution {
    public int maximumSaleItems(int[][] items, int budget) {
        int n = items.length;
        int[] multCount = new int[n + 1];
        int minPrice = Integer.MAX_VALUE;
        int maxFactor = 0;

        for (int i = 0; i < n; i++) {
            int[] item = items[i];
            int f = item[0];
            int p = item[1];
            multCount[f]++;
            if (f > maxFactor) maxFactor = f;
            if (p < minPrice) minPrice = p;
        }

        if (minPrice > budget) return 0;

        int half = maxFactor >>> 1;
        for (int f = 1; f <= half; f++) {
            int sum = multCount[f];
            if (sum != 0) {
                for (int m = f << 1; m <= maxFactor; m += f) {
                    sum += multCount[m];
                }
                multCount[f] = sum;
            }
        }

        int limit = (minPrice <= (budget >>> 1)) ? (minPrice << 1) : (budget + 1);
        long[] bundles = new long[n];
        int len = 0;
        long totalCost = 0;
        long totalAvail = 0;

        for (int i = 0; i < n; i++) {
            int p = items[i][1];
            if (p < limit) {
                int avail = multCount[items[i][0]] - 1;
                if (avail > 0) {
                    bundles[len++] = ((long) p << 32) | avail;
                    if (totalCost <= budget) {
                        totalCost += (long) p * avail;
                        totalAvail += avail;
                    }
                }
            }
        }

        if (totalCost <= budget) {
            return (int) ((totalAvail << 1) + (budget - totalCost) / minPrice);
        }

        long ans = 0;
        int remBudget = budget;
        int lo = 0, hi = len - 1;
        int rng = 0x9E3779B9;

        while (lo <= hi && remBudget >= minPrice) {
            rng ^= rng << 13;
            rng ^= rng >>> 17;
            rng ^= rng << 5;
            int pivotIdx = lo + ((rng & 0x7FFFFFFF) % (hi - lo + 1));
            int pivot = (int) (bundles[pivotIdx] >>> 32);

            int lt = lo, i = lo, gt = hi;
            long leftCost = 0;
            long leftAvail = 0;
            long eqAvail = 0;

            while (i <= gt) {
                long val = bundles[i];
                int p = (int) (val >>> 32);
                if (p < pivot) {
                    int cnt = (int) val;
                    if (leftCost <= remBudget) {
                        leftCost += (long) p * cnt;
                        leftAvail += cnt;
                    }
                    bundles[i] = bundles[lt];
                    bundles[lt] = val;
                    lt++;
                    i++;
                } else if (p > pivot) {
                    bundles[i] = bundles[gt];
                    bundles[gt] = val;
                    gt--;
                } else {
                    eqAvail += (int) val;
                    i++;
                }
            }

            if (leftCost > remBudget) {
                hi = lt - 1;
            } else {
                ans += leftAvail << 1;
                remBudget -= (int) leftCost;

                int canBuy = remBudget / pivot;
                if (canBuy <= eqAvail) {
                    ans += (long) canBuy << 1;
                    remBudget -= canBuy * pivot;
                    break;
                } else {
                    ans += eqAvail << 1;
                    remBudget -= (int) eqAvail * pivot;
                    lo = gt + 1;
                }
            }
        }

        ans += remBudget / minPrice;
        return (int) ans;
    }
}