import java.util.*;

/*
Problem Title: Minimum Tether Length for Crossing Cargo Bots

Problem Description:
In an automated warehouse, two groups of cargo bots move along the same straight corridor from opposite ends.
The positions of bots in group A and group B are given as two non-decreasing integer arrays a and b,
representing their current distances from the left end of the corridor.

A bot from group A may be paired with at most one bot from group B, and each bot from group B may also be
used at most once. A pair (a[i], b[j]) is considered safe to connect if the absolute difference between
their positions is at most L, where L is the tether length.

Your task is to find the minimum integer tether length L such that it is possible to create at least k
disjoint safe pairs.

You may choose any subset of bots from each group, but pairings must respect one-to-one matching.
The arrays can be large, so an efficient solution is required. A brute-force matching approach will not pass.

Return the minimum possible L. If it is impossible to form k pairs even with arbitrarily large L, return -1.

Constraints:
- 1 <= a.length, b.length <= 2 * 10^5
- 0 <= a[i], b[j] <= 10^9
- a and b are sorted in non-decreasing order
- 1 <= k <= 2 * 10^5
- Total input size should support an O((n + m) log V) style solution, where V is the coordinate range

Examples:
1) a = [1, 4, 8, 10], b = [2, 6, 9], k = 3
   Output: 2

2) a = [0, 5, 11], b = [3, 4], k = 3
   Output: -1
*/

public class Solution {

    /**
     * Computes the minimum integer tether length L such that at least k disjoint pairs
     * can be formed between sorted arrays a and b, where a pair is valid if
     * |a[i] - b[j]| <= L.
     *
     * Core idea:
     * 1. If k is larger than the size of either array, the answer is immediately -1,
     *    because one-to-one matching cannot create more than min(a.length, b.length) pairs.
     * 2. For a fixed L, we greedily count the maximum number of valid disjoint pairs
     *    using a classic two-pointer scan.
     * 3. The predicate "can form at least k pairs with tether length L" is monotonic:
     *    if it is true for some L, it remains true for any larger L.
     * 4. Therefore, binary search on L gives the minimum feasible answer.
     *
     * @param a sorted positions of bots in group A
     * @param b sorted positions of bots in group B
     * @param k required number of disjoint pairs
     * @return the minimum feasible tether length, or -1 if forming k pairs is impossible
     * Time complexity: O((n + m) log V), where n = a.length, m = b.length,
     * and V is the search range of possible distances
     * Space complexity: O(1) extra space
     */
    public int minimumTetherLength(int[] a, int[] b, int k) {
        // If we need more pairs than the number of available bots in either group,
        // then it is impossible no matter how large L becomes.
        if (k > a.length || k > b.length) {
            return -1;
        }

        // Binary search bounds:
        // The minimum possible tether length is 0.
        long low = 0L;

        // A safe upper bound for the answer is the largest possible coordinate difference.
        // Since coordinates are in [0, 1e9], the maximum absolute difference is at most 1e9.
        // We compute it from the actual arrays to keep the bound tight and intuitive.
        long high = Math.max(
                Math.abs((long) a[a.length - 1] - b[0]),
                Math.abs((long) b[b.length - 1] - a[0])
        );

        // Standard binary search for the first feasible L.
        while (low < high) {
            long mid = low + (high - low) / 2;

            // If mid is enough to create at least k pairs,
            // try to find an even smaller feasible tether length.
            if (canFormAtLeastKPairs(a, b, k, mid)) {
                high = mid;
            } else {
                // Otherwise, we must increase L.
                low = mid + 1;
            }
        }

        return (int) low;
    }

    /**
     * Checks whether it is possible to form at least k disjoint valid pairs
     * with a given tether length limit.
     *
     * Greedy two-pointer strategy:
     * - Because both arrays are sorted, we can scan from left to right.
     * - At each step, compare a[i] and b[j].
     * - If they are close enough (difference <= limit), we match them immediately.
     *   This is optimal for maximizing the number of pairs:
     *   using the earliest possible valid pair never hurts future choices.
     * - If a[i] is too small compared to b[j], then a[i] cannot match b[j] or any later b
     *   under the current limit, so we advance i.
     * - If b[j] is too small compared to a[i], then b[j] cannot match a[i] or any later a
     *   under the current limit, so we advance j.
     *
     * This greedy procedure computes the maximum number of disjoint valid pairs for the given limit.
     *
     * @param a sorted positions of bots in group A
     * @param b sorted positions of bots in group B
     * @param k target number of pairs
     * @param limit candidate tether length L
     * @return true if at least k pairs can be formed, otherwise false
     * Time complexity: O(n + m)
     * Space complexity: O(1)
     */
    public boolean canFormAtLeastKPairs(int[] a, int[] b, int k, long limit) {
        int i = 0;      // Pointer into array a
        int j = 0;      // Pointer into array b
        int pairs = 0;  // Number of valid disjoint pairs formed so far

        // Continue while both arrays still have unused elements.
        while (i < a.length && j < b.length) {
            long diff = (long) a[i] - b[j];

            // Case 1:
            // Current elements are close enough to form a valid pair.
            // We greedily match them and move both pointers forward.
            if (Math.abs(diff) <= limit) {
                pairs++;

                // Early exit:
                // As soon as we have at least k pairs, we can stop.
                if (pairs >= k) {
                    return true;
                }

                i++;
                j++;
            }
            // Case 2:
            // a[i] is too small compared to b[j].
            // Since arrays are sorted, a[i] will be even farther from later b values,
            // so a[i] cannot participate in any valid future pair under this limit.
            else if (a[i] < b[j]) {
                i++;
            }
            // Case 3:
            // b[j] is too small compared to a[i].
            // Similarly, b[j] cannot participate in any valid future pair under this limit.
            else {
                j++;
            }
        }

        return false;
    }

    /**
     * Demonstrates the solution on the sample test cases from the problem statement.
     *
     * @param args command-line arguments (unused)
     * @return nothing
     * Time complexity: O((n + m) log V) per demonstration call
     * Space complexity: O(1) extra space
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] a1 = {1, 4, 8, 10};
        int[] b1 = {2, 6, 9};
        int k1 = 3;
        int result1 = solution.minimumTetherLength(a1, b1, k1);
        System.out.println(result1); // Expected: 2

        int[] a2 = {0, 5, 11};
        int[] b2 = {3, 4};
        int k2 = 3;
        int result2 = solution.minimumTetherLength(a2, b2, k2);
        System.out.println(result2); // Expected: -1
    }
}