package LeetCode.Arrays;

import java.util.*;

public class LeetCode_1357_ApplyDiscountEveryNOrders {

    public static void main(String[] args) {
        int[] products = {1, 2, 3, 4, 5, 6, 7};
        int[] prices   = {100, 200, 300, 400, 300, 200, 100};

        CashierHashMap a = new CashierHashMap(3, 50, products, prices);
        System.out.println(a.getBill(new int[]{1, 2}, new int[]{1, 2}));
        System.out.println(a.getBill(new int[]{3, 7}, new int[]{10, 10}));
        System.out.println(a.getBill(new int[]{1, 2, 3, 4, 5, 6, 7}, new int[]{1, 1, 1, 1, 1, 1, 1}));
        System.out.println(a.getBill(new int[]{4}, new int[]{10}));

        CashierArray b = new CashierArray(3, 50, products, prices);
        System.out.println(b.getBill(new int[]{1, 2}, new int[]{1, 2}));
        System.out.println(b.getBill(new int[]{3, 7}, new int[]{10, 10}));
        System.out.println(b.getBill(new int[]{1, 2, 3, 4, 5, 6, 7}, new int[]{1, 1, 1, 1, 1, 1, 1}));
        System.out.println(b.getBill(new int[]{4}, new int[]{10}));
    }

    /* Approach 1: HashMap price lookup + customer counter
       Store productId -> price in a HashMap. Keep a running customerId
       counter. Each getBill sums price[product[i]] * amount[i], then, if
       customerId is a multiple of n, subtracts (payment * discount) / 100.
       Example: n = 3, discount = 50, first two bills pay full price; the
                third bill gets half off.
    */
    static class CashierHashMap {
        private final Map<Integer, Integer> price;
        private final int n;
        private final int discount;
        private int customerId;

        CashierHashMap(int n, int discount, int[] products, int[] prices) {
            this.n = n;
            this.discount = discount;
            this.customerId = 0;
            this.price = new HashMap<>();
            for (int i = 0; i < products.length; i++) {
                price.put(products[i], prices[i]);
            }
        }

        double getBill(int[] product, int[] amount) {
            customerId++;

            double payment = 0.0;
            for (int i = 0; i < product.length; i++) {
                payment += price.get(product[i]) * amount[i];
            }

            if (customerId % n == 0) {
                payment -= payment * discount / 100.0;
            }

            return payment;
        }
    }

    /* Approach 2: Dense array price lookup (product ids are bounded)
       When product ids are small (e.g. <= 200), replace the HashMap with an
       int[] indexed by product id — O(1) lookup with no boxing and no
       hashing. Everything else (customer counter, modulo check, discount)
       stays identical.
       Example: same sequence of bills as Approach 1 -> identical payments.
    */
    static class CashierArray {
        private final int[] priceById;
        private final int n;
        private final int discount;
        private int customerId;

        CashierArray(int n, int discount, int[] products, int[] prices) {
            this.n = n;
            this.discount = discount;
            this.customerId = 0;

            int maxId = 0;
            for (int p : products) maxId = Math.max(maxId, p);

            this.priceById = new int[maxId + 1];
            for (int i = 0; i < products.length; i++) {
                priceById[products[i]] = prices[i];
            }
        }

        double getBill(int[] product, int[] amount) {
            customerId++;

            double payment = 0.0;
            for (int i = 0; i < product.length; i++) {
                payment += priceById[product[i]] * amount[i];
            }

            if (customerId % n == 0) {
                payment -= payment * discount / 100.0;
            }

            return payment;
        }
    }
}

/* Complexity Analysis
   Let m = products.length (distinct products), k = number of items in a
   single getBill call, and M = max product id (bounded when ids are small).

   Approach 1: HashMap price lookup + customer counter
     Time : O(m) to build, O(k) per getBill.
     Space: O(m)  - HashMap entries for the m products, plus O(1) for n,
             discount and the counter.
     Key Observation: the discount is a pure per-customer modulo on the
             running counter, so it composes cleanly with any price lookup;
             a HashMap handles arbitrarily large or sparse product ids.

   Approach 2: Dense array price lookup (recommended when ids are bounded)
     Time : O(m + M) to build, O(k) per getBill.
     Space: O(M)     - int[M + 1] indexed by product id, plus the same O(1)
             scalars.
     Key Observation: when product ids are small and dense (the usual
             LeetCode setting), an int[] is strictly faster than a HashMap —
             no hashing, no boxing, no resize — and the per-getBill logic
             stays byte-for-byte the same; choose Approach 1 only when ids
             are large or sparse.
*/

