import java.util.*;

/*
 * Maximum Consecutive Free Lockers After One Reassignment
 *
 * Problem Description:
 * A school hallway has lockers numbered from 1 to n. Some lockers are currently occupied,
 * and their occupied positions are given in a strictly increasing integer array occupied.
 * You are allowed to reassign at most one student from one occupied locker to any currently
 * free locker. After this optional reassignment, you want to maximize the length of the
 * longest consecutive block of free lockers.
 *
 * Return the maximum possible number of consecutive free lockers after performing at most
 * one reassignment.
 *
 * A reassignment means choosing exactly one occupied locker, freeing it, and placing that
 * student into some other locker that is currently free. You may also choose to do nothing.
 * The moved student must still end up in a valid locker from 1 to n, and no two students may
 * occupy the same locker.
 *
 * Constraints:
 * - 1 <= n <= 10^9
 * - 1 <= occupied.length <= min(n, 2 * 10^5)
 * - 1 <= occupied[i] <= n
 * - occupied is strictly increasing
 *
 * Key Insight:
 * The occupied lockers split the hallway into free segments (gaps).
 * If we move one occupied locker:
 * 1) We free its current position.
 * 2) We must occupy some other currently free position.
 *
 * For an occupied locker at position occupied[i]:
 * - Let leftGap be the number of free lockers immediately to its left.
 * - Let rightGap be the number of free lockers immediately to its right.
 *
 * If we remove this occupied locker, the two neighboring free segments and this locker itself
 * merge into one free segment of length:
 *
 *     merged = leftGap + 1 + rightGap
 *
 * But we must place the moved student into some free locker:
 * - If there exists some OTHER free segment (not this merged segment) with length at least 1,
 *   then we can place the student there, and keep the full merged length.
 * - Otherwise, we must place the student somewhere inside the merged segment itself, which
 *   reduces the best free block there by 1, giving:
 *
 *     merged - 1 = leftGap + rightGap
 *
 * We compute this efficiently by:
 * - Building all gap lengths.
 * - Tracking the largest and second-largest gap lengths.
 * - For each occupied locker, checking whether there exists another gap with at least one free
 *   locker available for relocation.
 *
 * This yields an O(m) solution where m = occupied.length.
 */
public class Solution {

    /**
     * Computes the maximum possible length of a consecutive free locker block after performing
     * at most one reassignment.
     *
     * Algorithm outline:
     * 1. Compute all free gap lengths:
     *    - gap 0: before the first occupied locker
     *    - gap 1..m-1: between consecutive occupied lockers
     *    - gap m: after the last occupied locker
     *
     * 2. For each occupied locker occupied[i], determine:
     *    - leftGap = free lockers immediately to its left
     *    - rightGap = free lockers immediately to its right
     *    - merged = leftGap + 1 + rightGap
     *
     * 3. Decide whether the moved student can be placed outside this merged segment:
     *    - The merged segment is formed from exactly two neighboring gaps:
     *      gap i and gap i+1.
     *    - If there exists any other gap with length >= 1, then we can place the student there
     *      and keep the full merged length.
     *    - Otherwise, we must place the student inside the merged segment, so the best free
     *      block becomes merged - 1.
     *
     * 4. Also compare against the original maximum gap length, because doing nothing is allowed.
     *
     * @param n the total number of lockers, numbered from 1 to n
     * @param occupied the strictly increasing array of occupied locker positions
     * @return the maximum possible number of consecutive free lockers after at most one reassignment
     * Time complexity: O(m), where m = occupied.length
     * Space complexity: O(m), for storing gap lengths
     */
    public int maxConsecutiveFreeLockers(int n, int[] occupied) {
        int m = occupied.length;

        // There are m + 1 free gaps:
        // gap[0]   = free lockers before occupied[0]
        // gap[i]   = free lockers between occupied[i - 1] and occupied[i], for 1 <= i <= m - 1
        // gap[m]   = free lockers after occupied[m - 1]
        int[] gaps = new int[m + 1];

        // Gap before the first occupied locker.
        gaps[0] = occupied[0] - 1;

        // Gaps between consecutive occupied lockers.
        for (int i = 1; i < m; i++) {
            gaps[i] = occupied[i] - occupied[i - 1] - 1;
        }

        // Gap after the last occupied locker.
        gaps[m] = n - occupied[m - 1];

        // We need:
        // - the largest gap length
        // - how many times it appears
        // - the second largest gap length
        //
        // This allows us to answer:
        // "Among all gaps except two specific ones, is there any gap with length >= 1?"
        int maxGap = -1;
        int maxGapCount = 0;
        int secondMaxGap = -1;

        for (int gap : gaps) {
            if (gap > maxGap) {
                secondMaxGap = maxGap;
                maxGap = gap;
                maxGapCount = 1;
            } else if (gap == maxGap) {
                maxGapCount++;
            } else if (gap > secondMaxGap) {
                secondMaxGap = gap;
            }
        }

        // Doing nothing is always allowed, so initialize answer with the current largest free block.
        int answer = Math.max(0, maxGap);

        // Try moving each occupied locker once.
        for (int i = 0; i < m; i++) {
            // The occupied locker at occupied[i] sits between:
            // - gaps[i]   on its left
            // - gaps[i+1] on its right
            int leftGap = gaps[i];
            int rightGap = gaps[i + 1];

            // If we remove this occupied locker, these two gaps plus the locker itself
            // become one merged free segment.
            int merged = leftGap + 1 + rightGap;

            // We now need to know whether there exists some OTHER gap (not gaps[i], not gaps[i+1])
            // with at least one free locker where we can place the moved student.
            int bestOtherGap = bestGapExcludingTwo(gaps, i, i + 1, maxGap, maxGapCount, secondMaxGap);

            int candidate;
            if (bestOtherGap >= 1) {
                // We can place the student outside the merged segment.
                // Therefore the merged segment remains fully free.
                candidate = merged;
            } else {
                // No other free locker exists outside the merged segment.
                // So we must place the student somewhere inside the merged segment itself,
                // which breaks it by one occupied locker.
                candidate = merged - 1;
            }

            answer = Math.max(answer, candidate);
        }

        return answer;
    }

    /**
     * Returns the largest gap length among all gaps except the two excluded indices.
     *
     * This helper is optimized using:
     * - global maximum gap length
     * - count of how many times that maximum appears
     * - second maximum gap length
     *
     * Why this works:
     * - If the global maximum occurs in some non-excluded gap, then it is still the best.
     * - Otherwise, the best remaining gap is the second maximum.
     *
     * @param gaps the array of all gap lengths
     * @param excludeA first excluded gap index
     * @param excludeB second excluded gap index
     * @param maxGap the global maximum gap length
     * @param maxGapCount how many times maxGap appears
     * @param secondMaxGap the second largest distinct gap length, or -1 if none
     * @return the largest gap length among all non-excluded gaps; returns -1 if no such gap exists
     * Time complexity: O(1)
     * Space complexity: O(1)
     */
    public int bestGapExcludingTwo(int[] gaps, int excludeA, int excludeB, int maxGap, int maxGapCount, int secondMaxGap) {
        int excludedMaxCount = 0;

        if (gaps[excludeA] == maxGap) {
            excludedMaxCount++;
        }
        if (excludeB != excludeA && gaps[excludeB] == maxGap) {
            excludedMaxCount++;
        }

        int remainingMaxCount = maxGapCount - excludedMaxCount;

        if (remainingMaxCount > 0) {
            return maxGap;
        }

        return secondMaxGap;
    }

    /**
     * Demonstrates the solution on sample inputs and a few additional sanity checks.
     *
     * @param args command-line arguments (unused)
     * @return nothing
     * Time complexity: O(total input size of demonstrated examples)
     * Space complexity: O(max input size among demonstrated examples)
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int n1 = 12;
        int[] occupied1 = {3, 8};
        int result1 = solution.maxConsecutiveFreeLockers(n1, occupied1);
        System.out.println("Example 1:");
        System.out.println("n = " + n1 + ", occupied = " + Arrays.toString(occupied1));
        System.out.println("Maximum consecutive free lockers = " + result1);
        System.out.println("Expected = 9");
        System.out.println();

        int n2 = 10;
        int[] occupied2 = {2, 5, 9};
        int result2 = solution.maxConsecutiveFreeLockers(n2, occupied2);
        System.out.println("Example 2:");
        System.out.println("n = " + n2 + ", occupied = " + Arrays.toString(occupied2));
        System.out.println("Maximum consecutive free lockers = " + result2);
        System.out.println("Expected = 6");
        System.out.println();

        int n3 = 5;
        int[] occupied3 = {1, 2, 3, 4, 5};
        int result3 = solution.maxConsecutiveFreeLockers(n3, occupied3);
        System.out.println("All lockers occupied:");
        System.out.println("n = " + n3 + ", occupied = " + Arrays.toString(occupied3));
        System.out.println("Maximum consecutive free lockers = " + result3);
        System.out.println("Expected = 0");
        System.out.println();

        int n4 = 7;
        int[] occupied4 = {4};
        int result4 = solution.maxConsecutiveFreeLockers(n4, occupied4);
        System.out.println("Single occupied locker:");
        System.out.println("n = " + n4 + ", occupied = " + Arrays.toString(occupied4));
        System.out.println("Maximum consecutive free lockers = " + result4);
        System.out.println("Expected = 5");
        System.out.println();

        int n5 = 20;
        int[] occupied5 = {5, 10, 15};
        int result5 = solution.maxConsecutiveFreeLockers(n5, occupied5);
        System.out.println("Additional test:");
        System.out.println("n = " + n5 + ", occupied = " + Arrays.toString(occupied5));
        System.out.println("Maximum consecutive free lockers = " + result5);
    }
}