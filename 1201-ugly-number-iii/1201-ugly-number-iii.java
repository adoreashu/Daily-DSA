class Solution {
    public int nthUglyNumber(int n, int a, int b, int c) {
        long ab = (long) (a / gcd(a, b)) * b;
        long ac = (long) (a / gcd(a, c)) * c;
        long bc = (long) (b / gcd(b, c)) * c;
        long abc = (ab / gcd(c, (int) (ab % c))) * c;

        long periodCount = (abc / a - abc / ab)
                         + (abc / b - abc / bc)
                         + (abc / c - abc / ac) + 1;

        long x = (long) ((double) n * abc / periodCount);
        if (x > 2_000_000_000L) x = 2_000_000_000L;

        long cnt = (x / a - x / ab)
                 + (x / b - x / bc)
                 + (x / c - x / ac)
                 + (x / abc);

        if (cnt < n) {
            while (cnt < n) {
                long na = x - (x % a) + a;
                long nb = x - (x % b) + b;
                long nc = x - (x % c) + c;
                x = Math.min(na, Math.min(nb, nc));
                cnt++;
            }
        } else {
            x = Math.max(x - (x % a), Math.max(x - (x % b), x - (x % c)));
            while (cnt > n) {
                long y = x - 1;
                x = Math.max(y - (y % a), Math.max(y - (y % b), y - (y % c)));
                cnt--;
            }
        }

        return (int) x;
    }

    private int gcd(int x, int y) {
        while (y != 0) {
            int t = x % y;
            x = y;
            y = t;
        }
        return x;
    }
}