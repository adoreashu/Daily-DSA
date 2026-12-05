class Solution {
    private static final long ADJ_MASK =
            (1L << 0) | (1L << 24) | (1L << 26) | (1L << 50);

    public String resultingString(String s) {
        int n = s.length();
        if (n <= 1) return s;

        char[] buf = s.toCharArray();
        int top = 0;

        for (int i = 0; i < n; i++) {
            char c = buf[i];
            if (top > 0 && ((ADJ_MASK >>> (c - buf[top - 1] + 25)) & 1L) != 0) {
                top--;
            } else {
                buf[top++] = c;
            }
        }

        if (top == 0) return "";
        if (top == n) return s;
        return new String(buf, 0, top);
    }
}