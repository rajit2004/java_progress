package LeetCode.Arrays;

import java.util.*;

public class LeetCode_3947_MaxNumOfItemsFromSale_II {

    public static void main(String[] args) {
        int[][] items1 = {{1, 2}, {2, 3}};
        int budget1 = 10;
        System.out.println(maximumSaleItemsGreedy(items1, budget1));

        int[][] items2 = {{1, 3}, {2, 5}, {3, 7}};
        int budget2 = 20;
        System.out.println(maximumSaleItemsGreedy(items2, budget2));
    }

    /* Approach 1: Greedy with factor frequency preprocessing
       Sort items by price ascending. Compute freq[i] = number of items whose
       factor is a multiple of i (including i itself) using a sieve-like
       accumulation. The cheapest item price is mn. Iterate items in price
       order; for each item with factor f and price p, compute
         cnt = freq[f] - 1          // number of additional items acquired
         take = min(cnt, budget/p)  // how many times to buy this item
         ans += take * 2
         budget -= take * p
       Stop when p - mn > mn (buying this item is worse than buying the
       cheapest repeatedly). Finally add budget / mn to account for the
       cheapest item purchases with the remaining budget.
       Example: items = [[1,2],[2,3]], budget = 10 -> returns 6.
    */
    static int maximumSaleItemsGreedy(int[][] items, int budget) {
        Arrays.sort(items, (a, b) -> Integer.compare(a[1], b[1]));

        int mx = 0;
        for (int[] item : items) mx = Math.max(mx, item[0]);

        int[] freq = new int[mx + 1];
        for (int[] item : items) freq[item[0]]++;

        // freq[i] = #items whose factor is a multiple of i (including i)
        for (int i = 1; i <= mx; i++) {
            if (freq[i] > 0) {
                for (int j = i * 2; j <= mx; j += i) {
                    freq[i] += freq[j];
                }
            }
        }

        int mn = items[0][1];   // cheapest price
        int ans = 0;

        for (int[] item : items) {
            int factor = item[0], price = item[1];

            if (price - mn > mn) break;   // worse than repeatedly buying cheapest

            int cnt  = freq[factor] - 1;
            int take = Math.min(cnt, budget / price);

            ans += take * 2;
            budget -= take * price;
        }

        ans += budget / mn;
        return ans;
    }
}

/* Complexity Analysis
   Let n = items.length, M = max factor among all items.

   Approach 1: Greedy with factor frequency preprocessing
     Time : O(n log n + M log M + n)  - sort O(n log n), sieve-like
            accumulation O(M log M) (harmonic sum over multiples), linear
            scan O(n).
     Space: O(M)  - freq array of size M + 1.
     Key Observation: freq[i] counts how many items have a factor that is a
     multiple of i, so buying an item with factor i yields freq[i] items
     (including itself). The greedy processes items by increasing price,
     buying each as many times as its "extra items" count allows, then fills
     the remaining budget with the cheapest item.
*/

