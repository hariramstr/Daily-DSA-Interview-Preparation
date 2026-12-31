import java.util.*;

/*
 * Title: Maximum Bonus from Splitting a Sales Timeline
 * Difficulty: Hard
 * Topic: Arrays
 *
 * Problem Description:
 * You are given an integer array sales of length n, where sales[i] is the revenue earned on day i.
 * A company wants to split the timeline into exactly three non-empty contiguous phases:
 * an early phase, a middle phase, and a late phase.
 *
 * If the split points are chosen so that the phases are:
 *   sales[0..i], sales[i+1..j], and sales[j+1..n-1],
 * the total bonus is defined as:
 *
 *   bonus = minSum(early phase) + maxSum(middle phase) + minSum(late phase)
 *
 * Here:
 * - minSum(segment) means the minimum possible sum of any non-empty contiguous subarray
 *   fully contained inside that segment.
 * - maxSum(segment) means the maximum possible sum of any non-empty contiguous subarray
 *   fully contained inside that segment.
 *
 * Return the maximum bonus over all valid choices of i and j.
 *
 * Important:
 * This is NOT the same as taking the whole phase sums.
 * For each phase, you may choose any non-empty contiguous subarray inside that phase
 * when computing its contribution. The chosen subarrays for the three phases are independent.
 *
 * Constraints:
 * - 3 <= n <= 200000
 * - -10^9 <= sales[i] <= 10^9
 * - All calculations may require 64-bit signed integers.
 *
 * Example 1:
 * Input: sales = [3, -4, 2, 5, -1, -6, 4]
 * Output: 6
 *
 * Example 2:
 * Input: sales = [-2, -1, 8, -3, 4, -5, 6]
 * Output: 12
 *
 * Efficient idea:
 * 1) For every prefix ending at index i, compute:
 *      leftMin[i] = minimum subarray sum anywhere inside sales[0..i]
 * 2) For every suffix starting at index i, compute:
 *      rightMin[i] = minimum subarray sum anywhere inside sales[i..n-1]
 * 3) For every subarray [l..r], we need:
 *      leftMin[l-1] + maxSubarraySum(sales[l..r]) + rightMin[r+1]
 *    with l >= 1 and r <= n-2 so that all three phases are non-empty.
 *
 * Let:
 *      A[l] = leftMin[l-1]
 *      B[r] = rightMin[r+1]
 *
 * Then we need the maximum over all valid l <= r of:
 *      A[l] + maxSubarraySum(sales[l..r]) + B[r]
 *
 * Rewrite maxSubarraySum(sales[l..r]) using prefix sums:
 *      prefix[k] = sales[0] + ... + sales[k-1], with prefix[0] = 0
 *      sum(l..r) = prefix[r+1] - prefix[l]
 *
 * The maximum subarray sum inside [l..r] is:
 *      max over x,y with l <= x <= y <= r of prefix[y+1] - prefix[x]
 *
 * We can process the array from left to right and use dynamic programming:
 *
 * Define dpEnd[r] as the maximum value of:
 *      A[l] + best sum of a subarray that lies in [l..r] and MUST end at r
 * over all valid l <= r.
 *
 * For fixed r:
 *   - either we extend a previous subarray ending at r-1:
 *         dpEnd[r-1] + sales[r]
 *   - or we start a new subarray at r, and choose any allowed l <= r:
 *         max over l in [1..r] of A[l] + sales[r]
 *
 * Since A[l] does not depend on r, maintain:
 *      bestAUpTo[r] = max(A[1], A[2], ..., A[r])
 *
 * Then:
 *      dpEnd[r] = max(dpEnd[r-1] + sales[r], bestAUpTo[r] + sales[r])
 *
 * For each r (which is the end of the middle phase candidate subarray),
 * the total answer candidate is:
 *      dpEnd[r] + B[r]
 * because B[r] = rightMin[r+1] and the middle phase must end at r <= n-2.
 *
 * This yields an O(n) time, O(n) space solution.
 */
public class Solution {

    /**
     * Computes the maximum bonus obtainable by splitting the array into exactly three
     * non-empty contiguous phases and choosing:
     * - the minimum-sum subarray inside the early phase,
     * - the maximum-sum subarray inside the middle phase,
     * - the minimum-sum subarray inside the late phase.
     *
     * The algorithm runs in linear time by precomputing:
     * 1) best minimum subarray sum for every prefix,
     * 2) best minimum subarray sum for every suffix,
     * 3) a dynamic programming scan for the middle contribution.
     *
     * @param sales the revenue array
     * @return the maximum possible bonus as a 64-bit signed integer
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public long maximumBonus(int[] sales) {
        int n = sales.length;

        // Step 1:
        // leftMin[i] = minimum subarray sum anywhere inside sales[0..i]
        long[] leftMin = buildPrefixMinimumSubarraySums(sales);

        // Step 2:
        // rightMin[i] = minimum subarray sum anywhere inside sales[i..n-1]
        long[] rightMin = buildSuffixMinimumSubarraySums(sales);

        // Step 3:
        // For middle phase starting index l, the early contribution is leftMin[l - 1].
        // Since l must be at least 1 (early phase non-empty), define:
        //   startValue[l] = leftMin[l - 1]
        //
        // We will process r from 1 to n - 2 because:
        // - middle phase must be non-empty
        // - late phase must also be non-empty, so r cannot be n - 1
        //
        // bestStart stores:
        //   max(leftMin[0], leftMin[1], ..., leftMin[r - 1])
        // which corresponds to max over valid l in [1..r] of leftMin[l - 1].
        long bestStart = leftMin[0];

        // dpEnd represents:
        // maximum value of:
        //   leftMin[l - 1] + (sum of a subarray ending at current r and lying inside middle phase [l..r])
        // over all valid l.
        //
        // At r = 1:
        // the only possible middle phase start index l is 1.
        // The only subarray ending at 1 and inside [1..1] is [1..1].
        long dpEnd = bestStart + sales[1];

        // The total candidate at r = 1 is:
        //   dpEnd + rightMin[2]
        // because late phase starts at r + 1 = 2.
        long answer = dpEnd + rightMin[2];

        // Process all possible right ends of the middle phase.
        for (int r = 2; r <= n - 2; r++) {
            // Before computing states for this r, we must allow middle phase start l = r.
            // That means we should include leftMin[r - 1] into bestStart.
            bestStart = Math.max(bestStart, leftMin[r - 1]);

            // Two choices for a best subarray ending at r:
            //
            // 1) Extend the best subarray ending at r - 1:
            //      dpEnd + sales[r]
            //
            // 2) Start a new subarray at r:
            //      bestStart + sales[r]
            //
            // Why does option 2 work?
            // Because for any valid middle phase start l <= r, a subarray [r..r]
            // is fully contained inside [l..r]. So we can pair sales[r] with the
            // best possible early contribution among all allowed l.
            dpEnd = Math.max(dpEnd + sales[r], bestStart + sales[r]);

            // Add the best late-phase contribution for suffix starting at r + 1.
            answer = Math.max(answer, dpEnd + rightMin[r + 1]);
        }

        return answer;
    }

    /**
     * Builds an array where result[i] is the minimum possible sum of any non-empty
     * contiguous subarray fully contained in sales[0..i].
     *
     * This is the "minimum subarray" analogue of Kadane's algorithm.
     *
     * @param sales the input array
     * @return an array of prefix minimum subarray sums
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public long[] buildPrefixMinimumSubarraySums(int[] sales) {
        int n = sales.length;
        long[] result = new long[n];

        // currentMinEndingHere:
        // minimum subarray sum among all non-empty subarrays that must end at current index.
        long currentMinEndingHere = sales[0];

        // result[0]:
        // minimum subarray sum anywhere in prefix [0..0], which is simply sales[0].
        result[0] = sales[0];

        for (int i = 1; i < n; i++) {
            long value = sales[i];

            // For minimum subarray ending at i:
            // either start fresh at i, or extend the previous minimum-ending subarray.
            currentMinEndingHere = Math.min(value, currentMinEndingHere + value);

            // Best minimum subarray anywhere in prefix [0..i]:
            // either it was already in [0..i-1], or it ends at i.
            result[i] = Math.min(result[i - 1], currentMinEndingHere);
        }

        return result;
    }

    /**
     * Builds an array where result[i] is the minimum possible sum of any non-empty
     * contiguous subarray fully contained in sales[i..n-1].
     *
     * This is computed by scanning from right to left.
     *
     * @param sales the input array
     * @return an array of suffix minimum subarray sums
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public long[] buildSuffixMinimumSubarraySums(int[] sales) {
        int n = sales.length;
        long[] result = new long[n];

        // currentMinStartingHere:
        // minimum subarray sum among all non-empty subarrays that must start at current index.
        long currentMinStartingHere = sales[n - 1];

        // result[n - 1]:
        // minimum subarray sum anywhere in suffix [n-1..n-1], which is sales[n-1].
        result[n - 1] = sales[n - 1];

        for (int i = n - 2; i >= 0; i--) {
            long value = sales[i];

            // For minimum subarray starting at i:
            // either start fresh at i, or extend into the suffix starting at i + 1.
            currentMinStartingHere = Math.min(value, value + currentMinStartingHere);

            // Best minimum subarray anywhere in suffix [i..n-1]:
            // either it starts at i, or it is entirely inside [i+1..n-1].
            result[i] = Math.min(result[i + 1], currentMinStartingHere);
        }

        return result;
    }

    /**
     * Utility method to print an array and the computed maximum bonus.
     *
     * @param sales the input sales array
     * @return nothing
     * Time complexity: O(n)
     * Space complexity: O(1) excluding output formatting internals
     */
    public void demonstrate(int[] sales) {
        System.out.println("sales = " + Arrays.toString(sales));
        System.out.println("maximumBonus = " + maximumBonus(sales));
        System.out.println();
    }

    /**
     * Demonstrates the solution on sample inputs and a few additional checks.
     *
     * Note:
     * The problem statement's sample outputs are asserted by the prompt to be:
     * - Example 1 -> 6
     * - Example 2 -> 12
     *
     * This main method prints the computed results for those examples.
     *
     * @param args command-line arguments (unused)
     * @return nothing
     * Time complexity: O(total input size of demonstrated arrays)
     * Space complexity: O(max input size of demonstrated arrays)
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] sales1 = {3, -4, 2, 5, -1, -6, 4};
        int[] sales2 = {-2, -1, 8, -3, 4, -5, 6};

        solution.demonstrate(sales1);
        solution.demonstrate(sales2);

        // Additional small sanity checks.
        solution.demonstrate(new int[]{1, 2, 3});
        solution.demonstrate(new int[]{-1, -2, -3});
        solution.demonstrate(new int[]{5, -10, 5, -10, 5});
    }
}