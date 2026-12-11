import java.util.*;

/*
Title: Count Playlist Pairs With Exact Mood Gap
Difficulty: Medium
Topic: Two Pointers

Problem Description:
You are given an integer array moods representing the mood score of songs in a music library.
Two songs form a valid pair if the absolute difference between their mood scores is exactly equal
to a given integer gap. Your task is to return the number of distinct index pairs (i, j) such that
i < j and |moods[i] - moods[j]| = gap.

A pair is based on indices, not just values. This means duplicates matter: if the same value appears
multiple times, each matching index combination should be counted separately. For example, if gap = 0,
then every pair of equal values is valid. Because the number of valid pairs can be large, make sure
your solution handles large inputs efficiently.

You should design an algorithm better than O(n^2). A common interview expectation is to sort the array
first and then use a two-pointer strategy to count matching groups carefully, especially when duplicates
are present.

Constraints:
- 1 <= moods.length <= 100000
- -1000000000 <= moods[i] <= 1000000000
- 0 <= gap <= 1000000000

Example 1:
Input: moods = [1, 5, 3, 3, 7], gap = 2
Output: 4
Explanation: Valid pairs are formed by values (1,3), (1,3), (3,5), and (5,7). The two 3s create
two separate index pairs with 1.

Example 2:
Input: moods = [4, 4, 4, 6, 6], gap = 0
Output: 4
Explanation: Only equal-value pairs count when gap = 0. There are C(3,2) = 3 pairs among the three 4s
and C(2,2) = 1 pair among the two 6s, for a total of 4.
*/

public class Solution {

    /**
     * Counts the number of distinct index pairs (i, j) such that i < j and
     * |moods[i] - moods[j]| == gap.
     *
     * This method sorts the array and then uses a careful two-pointer strategy.
     * It correctly handles duplicates, including the special case gap == 0.
     *
     * @param moods the array of song mood scores
     * @param gap the exact absolute difference required between two songs
     * @return the total number of valid index pairs
     *
     * Time complexity: O(n log n) due to sorting, followed by O(n) scanning
     * Space complexity: O(n) because we clone the input array before sorting
     */
    public long countPairsWithExactGap(int[] moods, int gap) {
        if (moods == null || moods.length < 2) {
            return 0L;
        }

        int[] sorted = moods.clone();
        Arrays.sort(sorted);

        if (gap == 0) {
            return countEqualValuePairs(sorted);
        }

        return countPairsWithPositiveGap(sorted, gap);
    }

    /**
     * Counts valid pairs when gap == 0.
     *
     * In this case, only equal values can form valid pairs. After sorting, equal
     * values appear in contiguous groups. If a value appears k times, then it
     * contributes k * (k - 1) / 2 index pairs.
     *
     * @param sorted the sorted mood array
     * @return the number of pairs whose values are equal
     *
     * Time complexity: O(n)
     * Space complexity: O(1) extra space beyond the sorted array
     */
    public long countEqualValuePairs(int[] sorted) {
        long totalPairs = 0L;
        int n = sorted.length;
        int i = 0;

        while (i < n) {
            int j = i;

            while (j < n && sorted[j] == sorted[i]) {
                j++;
            }

            long frequency = j - i;
            totalPairs += frequency * (frequency - 1) / 2;

            i = j;
        }

        return totalPairs;
    }

    /**
     * Counts valid pairs when gap > 0 using two pointers on the sorted array.
     *
     * Core idea:
     * - Because the array is sorted, for indices left < right, we know
     *   sorted[right] - sorted[left] >= 0.
     * - So to satisfy absolute difference == gap, it is enough to find
     *   sorted[right] - sorted[left] == gap.
     * - When a match is found, duplicates must be counted carefully:
     *   if value A appears countLeft times and value B appears countRight times,
     *   then they contribute countLeft * countRight pairs.
     *
     * @param sorted the sorted mood array
     * @param gap the required positive difference
     * @return the number of valid pairs
     *
     * Time complexity: O(n)
     * Space complexity: O(1) extra space beyond the sorted array
     */
    public long countPairsWithPositiveGap(int[] sorted, int gap) {
        long totalPairs = 0L;
        int n = sorted.length;

        int left = 0;
        int right = 1;

        while (left < n && right < n) {
            if (left == right) {
                right++;
                continue;
            }

            long difference = (long) sorted[right] - sorted[left];

            if (difference < gap) {
                right++;
            } else if (difference > gap) {
                left++;
            } else {
                int leftValue = sorted[left];
                int rightValue = sorted[right];

                long leftCount = 0L;
                while (left < n && sorted[left] == leftValue) {
                    left++;
                    leftCount++;
                }

                long rightCount = 0L;
                while (right < n && sorted[right] == rightValue) {
                    right++;
                    rightCount++;
                }

                totalPairs += leftCount * rightCount;
            }
        }

        return totalPairs;
    }

    /**
     * Runs a demonstration of the solution using the sample inputs from the problem.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     *
     * Time complexity: O(1) for the fixed demo size, excluding the called method costs
     * Space complexity: O(1) extra space for the demo itself
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] moods1 = {1, 5, 3, 3, 7};
        int gap1 = 2;
        long result1 = solution.countPairsWithExactGap(moods1, gap1);
        System.out.println("Example 1:");
        System.out.println("Input: moods = " + Arrays.toString(moods1) + ", gap = " + gap1);
        System.out.println("Output: " + result1);
        System.out.println("Expected: 4");
        System.out.println();

        int[] moods2 = {4, 4, 4, 6, 6};
        int gap2 = 0;
        long result2 = solution.countPairsWithExactGap(moods2, gap2);
        System.out.println("Example 2:");
        System.out.println("Input: moods = " + Arrays.toString(moods2) + ", gap = " + gap2);
        System.out.println("Output: " + result2);
        System.out.println("Expected: 4");
        System.out.println();

        int[] moods3 = {1, 1, 3, 3};
        int gap3 = 2;
        long result3 = solution.countPairsWithExactGap(moods3, gap3);
        System.out.println("Additional Test 1:");
        System.out.println("Input: moods = " + Arrays.toString(moods3) + ", gap = " + gap3);
        System.out.println("Output: " + result3);
        System.out.println("Expected: 4");
        System.out.println();

        int[] moods4 = {-5, -3, -3, -1, 1};
        int gap4 = 2;
        long result4 = solution.countPairsWithExactGap(moods4, gap4);
        System.out.println("Additional Test 2:");
        System.out.println("Input: moods = " + Arrays.toString(moods4) + ", gap = " + gap4);
        System.out.println("Output: " + result4);
        System.out.println("Expected: 5");
    }
}