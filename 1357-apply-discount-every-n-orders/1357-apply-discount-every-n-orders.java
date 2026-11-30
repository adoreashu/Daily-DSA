class Cashier {
    private final int n;
    private final double discountMultiplier;
    private final int[] priceMap;
    private int customerCount;

    public Cashier(int n, int discount, int[] products, int[] prices) {
        this.n = n;
        this.discountMultiplier = (100 - discount) / 100.0;
        this.priceMap = new int[201];

        for (int i = 0, len = products.length; i < len; i++) {
            priceMap[products[i]] = prices[i];
        }
    }

    public double getBill(int[] product, int[] amount) {
        final int[] prices = this.priceMap;
        int bill = 0;

        for (int i = 0, len = product.length; i < len; i++) {
            bill += prices[product[i]] * amount[i];
        }

        if (++customerCount == n) {
            customerCount = 0;
            return bill * discountMultiplier;
        }

        return bill;
    }
}