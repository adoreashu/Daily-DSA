class Solution {
    private static final String[] STATES = {"Invalid", "Green", "Orange", "Red"};

    public String trafficSignal(int timer) {
        int d30 = timer - 30;
        int isGreen = ((timer | -timer) >>> 31) ^ 1;
        int isOrange = ((d30 | -d30) >>> 31) ^ 1;
        int isRed = ~((timer - 31) | (90 - timer)) >>> 31;
        int idx = (isGreen | isRed) | ((isOrange | isRed) << 1);
        return STATES[idx];
    }
}