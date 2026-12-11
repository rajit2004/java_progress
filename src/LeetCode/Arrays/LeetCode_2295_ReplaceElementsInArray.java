package LeetCode.Arrays;

import java.util.*;

public class LeetCode_2295_ReplaceElementsInArray {

    public static void main(String[] args) {
        int[] nums1 = {1, 2, 4, 6};
        int[][] ops1 = {{1, 3}, {4, 7}, {6, 1}};
        System.out.println(Arrays.toString(arrayChangeBackwardMap(nums1.clone(), ops1)));
        System.out.println(Arrays.toString(arrayChangePositionMap(nums1.clone(), ops1)));

        int[] nums2 = {1, 2};
        int[][] ops2 = {{1, 3}, {2, 1}, {3, 2}};
        System.out.println(Arrays.toString(arrayChangeBackwardMap(nums2.clone(), ops2)));
        System.out.println(Arrays.toString(arrayChangePositionMap(nums2.clone(), ops2)));
    }

    /* Approach 1: Backward map of final replacements
       Process operations from last to first, building trans[x] = the value x
       eventually turns into after all later operations. For each op (x, y):
         trans[x] = trans.containsKey(y) ? trans[y] : y
       Then sweep nums once: for each element, if it appears in trans, replace
       it with trans[value]. Each original value needs only one lookup.
       Example: nums = [1,2,4,6], ops = [[1,3],[4,7],[6,1]]
                backward: trans[6]=1, trans[4]=7, trans[1]=3 (3 not in trans)
                sweep: 1->3, 2 unchanged, 4->7, 6->1 -> [3,2,7,1].
    */
    static int[] arrayChangeBackwardMap(int[] nums, int[][] operations) {
        Map<Integer, Integer> trans = new HashMap<>();

        for (int i = operations.length - 1; i >= 0; i--) {
            int x = operations[i][0];
            int y = operations[i][1];
            trans.put(x, trans.containsKey(y) ? trans.get(y) : y);
        }

        for (int i = 0; i < nums.length; i++) {
            if (trans.containsKey(nums[i])) {
                nums[i] = trans.get(nums[i]);
            }
        }

        return nums;
    }

    /* Approach 2: Forward position map
       Maintain pos[value] = index in nums where that value currently lives
       (values are unique by problem guarantee). For each operation (x, y):
         - move nums[pos[x]] to y;
         - remove x from pos, insert y at the same index.
       This applies each operation in place, so no backward precomputation is
       needed.
       Example: nums = [1,2,4,6], ops = [[1,3],[4,7],[6,1]]
                pos = {1:0, 2:1, 4:2, 6:3}
                (1,3): nums[0]=3, pos: {3:0, 2:1, 4:2, 6:3}
                (4,7): nums[2]=7, pos: {3:0, 2:1, 7:2, 6:3}
                (6,1): nums[3]=1, pos: {3:0, 2:1, 7:2, 1:3}
                -> [3,2,7,1].
    */
    static int[] arrayChangePositionMap(int[] nums, int[][] operations) {
        int n = nums.length;
        Map<Integer, Integer> pos = new HashMap<>();

        for (int i = 0; i < n; i++) {
            pos.put(nums[i], i);
        }

        for (int[] op : operations) {
            int x = op[0];
            int y = op[1];

            int idx = pos.get(x);
            nums[idx] = y;
            pos.remove(x);
            pos.put(y, idx);
        }

        return nums;
    }
}

/* Complexity Analysis
   Let n = nums.length and m = operations.length.

   Approach 1: Backward map of final replacements
     Time : O(n + m)  - one backward pass over operations, one forward pass
            over nums.
     Space: O(m)  - trans map has at most one entry per distinct left-hand
            side of the operations.
     Key Observation: processing operations in reverse lets each value learn
            its final destination in one lookup — later operations overwrite
            earlier ones only if chained, so trans[x] = final(trans[y] or y)
            captures the whole chain.

   Approach 2: Forward position map (recommended when replaying is natural)
     Time : O(n + m)  - O(n) to seed pos, then one O(1) update per
            operation.
     Space: O(n)  - pos map holds at most n distinct live values.
     Key Observation: because values in nums are guaranteed unique at every
            point, the position map lets each operation be applied in place
            with three O(1) map operations — no separate preprocessing pass
            over the operations is needed, which is more natural when the
            operations arrive as a stream.
*/

