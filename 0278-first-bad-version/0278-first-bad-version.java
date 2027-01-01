public class Solution extends VersionControl {
    public int firstBadVersion(int n) {
        if (n == 1 || isBadVersion(1)) return 1;

        int lo = 1;
        int hi = 2;
        while (hi < n && !isBadVersion(hi)) {
            lo = hi;
            hi = (hi > (n >>> 1)) ? n : (hi << 1);
        }

        lo++;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (isBadVersion(mid)) {
                hi = mid;
            } else {
                lo = mid + 1;
            }
        }
        return lo;
    }
}