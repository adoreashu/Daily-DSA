class Solution {
    private static final long LUT = 0x8741_4431_2221L;

    public int flipLights(int n, int presses) {
        int r = Math.min(n, 3) - 1;
        int c = Math.min(presses, 3);
        return (int) ((LUT >>> ((r << 4) | (c << 2))) & 0xFL);
    }
}