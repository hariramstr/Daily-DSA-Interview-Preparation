import java.util.*;

/*
Problem Title: Minimum Signal Delay to Sync Beacon Rings

Problem Description:
You are given n circular beacon rings placed along a straight coastline. Ring i is centered at
position positions[i] and can broadcast a synchronization pulse after a configurable signal delay.
If the global delay is set to D, then ring i can directly synchronize any ring whose center lies
within distance powers[i] * D from it. Synchronization is directional only through reachability:
if ring A can reach ring B, and ring B can reach ring C, then A can indirectly synchronize C.
A network is considered fully synchronized if there exists at least one starting ring from which
every other ring can be reached through a sequence of direct synchronizations.

Your task is to find the minimum non-negative integer delay D such that the beacon network becomes
fully synchronized.

Formally, for a chosen D, construct a directed graph where there is an edge i -> j if
|positions[i] - positions[j]| <= powers[i] * D and i != j. Return the smallest integer D for
which at least one node can reach all other nodes.

Constraints:
- 1 <= n <= 2 * 10^5
- 0 <= positions[i] <= 10^9
- positions is strictly increasing
- 1 <= powers[i] <= 10^9
- The answer fits in a 64-bit signed integer

Key idea:
Because positions are sorted on a line, for a fixed delay D each node i can directly reach a
contiguous interval of indices [L[i], R[i]]. We need to know whether there exists some start node
whose transitive closure covers the entire index range [0, n - 1].

This property is monotone in D:
- If delay D works, then any larger delay also works.
So we can binary search the minimum D.

For a fixed D:
1. Compute for every node i the directly reachable index interval [L[i], R[i]].
2. Compute left-closure:
   leftMost[i] = smallest index reachable from i using only repeated propagation.
3. Compute right-closure:
   rightMost[i] = largest index reachable from i using only repeated propagation.
4. If there exists i with leftMost[i] == 0 and rightMost[i] == n - 1, then D works.

The closure computations are done efficiently using segment trees:
- leftMost[i] = minimum leftMost[j] over j in [L[i], i]
- rightMost[i] = maximum rightMost[j] over j in [i, R[i]]

Because every direct reach interval is contiguous on the line, repeatedly expanding through
reachable nodes is equivalent to repeatedly merging overlapping reachable intervals.
*/
public class Solution {

    /**
     * Finds the minimum non-negative integer delay D such that there exists at least one ring
     * from which all other rings are reachable through directed propagation.
     *
     * Time complexity:
     * - O(n log n log Answer)
     *   Each feasibility check is O(n log n), and binary search performs O(log Answer) checks.
     *
     * Space complexity:
     * - O(n)
     *
     * @param positions strictly increasing positions of beacon rings on the line
     * @param powers transmission power multiplier for each ring
     * @return the minimum integer delay D that makes the network fully synchronizable
     */
    public long minimumSignalDelay(int[] positions, int[] powers) {
        int n = positions.length;
        if (n <= 1) {
            return 0L;
        }

        long low = 0L;
        long high = 1L;

        // First, find an upper bound that definitely works.
        // Since the answer is guaranteed to fit in signed 64-bit, doubling is safe conceptually.
        while (!canSynchronize(positions, powers, high)) {
            high <<= 1;
        }

        // Standard binary search on the monotone predicate:
        // "canSynchronize(D)" is false ... false, then true ... true.
        while (low < high) {
            long mid = low + ((high - low) >>> 1);
            if (canSynchronize(positions, powers, mid)) {
                high = mid;
            } else {
                low = mid + 1;
            }
        }

        return low;
    }

    /**
     * Checks whether a given delay D is sufficient so that some starting ring can reach all rings.
     *
     * Detailed plan for a fixed D:
     * 1. For each ring i, compute the direct reach interval [L[i], R[i]] in index space.
     * 2. Compute leftMost[i]:
     *    the smallest index reachable from i after any number of propagation steps.
     *    Since all reachable nodes from i on the left must come from nodes inside [L[i], i],
     *    we process i from left to right and query the minimum leftMost in that interval.
     * 3. Compute rightMost[i]:
     *    the largest index reachable from i after any number of propagation steps.
     *    Symmetrically, process from right to left and query the maximum rightMost in [i, R[i]].
     * 4. If for some i we have leftMost[i] == 0 and rightMost[i] == n - 1, then i reaches all.
     *
     * Why this works:
     * - Directly reachable nodes from i form a contiguous block because positions are sorted.
     * - Any propagation from i can only continue through nodes inside that block, whose own
     *   closures can further expand the block.
     * - Taking the minimum left closure and maximum right closure over the directly reachable
     *   block exactly captures the full transitive closure on a line.
     *
     * Time complexity:
     * - O(n log n)
     *
     * Space complexity:
     * - O(n)
     *
     * @param positions strictly increasing positions of beacon rings
     * @param powers power multiplier of each ring
     * @param delay candidate delay D
     * @return true if this delay allows full synchronization from at least one start ring
     */
    public boolean canSynchronize(int[] positions, int[] powers, long delay) {
        int n = positions.length;

        int[] left = new int[n];
        int[] right = new int[n];

        // ------------------------------------------------------------
        // Step 1: Compute direct reach interval [left[i], right[i]].
        //
        // For ring i, direct range is:
        //   positions[i] - powers[i] * delay  ...  positions[i] + powers[i] * delay
        //
        // Because positions[] is sorted, the set of reachable indices is contiguous.
        // We use two binary searches per node:
        // - lowerBound for the left endpoint
        // - upperBound for the right endpoint
        // ------------------------------------------------------------
        for (int i = 0; i < n; i++) {
            long reach = safeMultiply(powers[i], delay);
            long minPos = (long) positions[i] - reach;
            long maxPos = (long) positions[i] + reach;

            left[i] = lowerBound(positions, minPos);
            right[i] = upperBound(positions, maxPos) - 1;
        }

        // ------------------------------------------------------------
        // Step 2: Compute leftMost[i].
        //
        // Meaning:
        //   leftMost[i] = smallest index reachable from i by repeated propagation.
        //
        // Recurrence:
        //   Since i can directly reach every node j in [left[i], right[i]],
        //   and in particular every j in [left[i], i],
        //   the farthest-left place i can eventually reach is:
        //
        //   min(leftMost[j]) for j in [left[i], i]
        //
        // Why only [left[i], i] and not the whole [left[i], right[i]]?
        //   Because when computing leftMost from left to right, values for j > i are not known yet.
        //   Also, to move further left, only nodes at or left of i matter.
        //
        // We maintain a segment tree storing leftMost values already computed.
        // ------------------------------------------------------------
        int[] leftMost = new int[n];
        MinSegmentTree minTree = new MinSegmentTree(n);

        for (int i = 0; i < n; i++) {
            if (left[i] == i) {
                // Ring i cannot directly reach any earlier ring.
                // So the leftmost it can reach is at least itself.
                leftMost[i] = i;
            } else {
                // Query the minimum leftMost among all directly reachable nodes on the left side,
                // including itself.
                leftMost[i] = minTree.query(left[i], i);
            }
            minTree.update(i, leftMost[i]);
        }

        // ------------------------------------------------------------
        // Step 3: Compute rightMost[i].
        //
        // Meaning:
        //   rightMost[i] = largest index reachable from i by repeated propagation.
        //
        // Symmetric recurrence:
        //   rightMost[i] = max(rightMost[j]) for j in [i, right[i]]
        //
        // We process from right to left so that all needed values are already known.
        // A segment tree stores rightMost values.
        // ------------------------------------------------------------
        int[] rightMost = new int[n];
        MaxSegmentTree maxTree = new MaxSegmentTree(n);

        for (int i = n - 1; i >= 0; i--) {
            if (right[i] == i) {
                rightMost[i] = i;
            } else {
                rightMost[i] = maxTree.query(i, right[i]);
            }
            maxTree.update(i, rightMost[i]);
        }

        // ------------------------------------------------------------
        // Step 4: Check whether some node covers the entire array.
        //
        // If a node can eventually reach index 0 on the left and index n-1 on the right,
        // then it can reach every index in between as well because reachability intervals
        // on a line remain contiguous under propagation.
        // ------------------------------------------------------------
        for (int i = 0; i < n; i++) {
            if (leftMost[i] == 0 && rightMost[i] == n - 1) {
                return true;
            }
        }

        return false;
    }

    /**
     * Multiplies two non-negative values safely with saturation at Long.MAX_VALUE.
     * This avoids overflow when computing powers[i] * delay.
     *
     * Time complexity:
     * - O(1)
     *
     * Space complexity:
     * - O(1)
     *
     * @param a first factor
     * @param b second factor
     * @return a * b if it fits in long, otherwise Long.MAX_VALUE
     */
    public long safeMultiply(long a, long b) {
        if (a == 0 || b == 0) {
            return 0L;
        }
        if (a > Long.MAX_VALUE / b) {
            return Long.MAX_VALUE;
        }
        return a * b;
    }

    /**
     * Returns the first index i such that arr[i] >= target.
     * Standard lower bound on a sorted int array.
     *
     * Time complexity:
     * - O(log n)
     *
     * Space complexity:
     * - O(1)
     *
     * @param arr sorted array
     * @param target target value
     * @return first index with value >= target, or arr.length if none exists
     */
    public int lowerBound(int[] arr, long target) {
        int lo = 0;
        int hi = arr.length;
        while (lo < hi) {
            int mid = lo + ((hi - lo) >>> 1);
            if ((long) arr[mid] >= target) {
                hi = mid;
            } else {
                lo = mid + 1;
            }
        }
        return lo;
    }

    /**
     * Returns the first index i such that arr[i] > target.
     * Standard upper bound on a sorted int array.
     *
     * Time complexity:
     * - O(log n)
     *
     * Space complexity:
     * - O(1)
     *
     * @param arr sorted array
     * @param target target value
     * @return first index with value > target, or arr.length if none exists
     */
    public int upperBound(int[] arr, long target) {
        int lo = 0;
        int hi = arr.length;
        while (lo < hi) {
            int mid = lo + ((hi - lo) >>> 1);
            if ((long) arr[mid] > target) {
                hi = mid;
            } else {
                lo = mid + 1;
            }
        }
        return lo;
    }

    /**
     * Demonstrates the solution on sample-style inputs and prints the results.
     *
     * Note:
     * The examples in the prompt contain inconsistent explanations. This implementation follows
     * the formal problem statement exactly and computes the correct answer from the defined graph.
     *
     * Time complexity:
     * - O(total n log n log Answer) over the demonstrated test cases
     *
     * Space complexity:
     * - O(max n)
     *
     * @param args command-line arguments, unused
     * @return nothing
     */
    public static void main(String[] args) {
        Solution sol = new Solution();

        int[] positions1 = {0, 4, 9};
        int[] powers1 = {2, 1, 3};
        System.out.println(sol.minimumSignalDelay(positions1, powers1));

        int[] positions2 = {1, 3, 8, 14};
        int[] powers2 = {1, 2, 1, 10};
        System.out.println(sol.minimumSignalDelay(positions2, powers2));

        int[] positions3 = {0};
        int[] powers3 = {5};
        System.out.println(sol.minimumSignalDelay(positions3, powers3));
    }

    /**
     * Segment tree for range minimum query and point update.
     */
    static class MinSegmentTree {
        private final int size;
        private final int[] tree;
        private static final int INF = Integer.MAX_VALUE;

        /**
         * Builds an empty min segment tree.
         *
         * Time complexity:
         * - O(n)
         *
         * Space complexity:
         * - O(n)
         *
         * @param n number of elements
         */
        MinSegmentTree(int n) {
            int s = 1;
            while (s < n) {
                s <<= 1;
            }
            this.size = s;
            this.tree = new int[size << 1];
            Arrays.fill(tree, INF);
        }

        /**
         * Sets position index to value.
         *
         * Time complexity:
         * - O(log n)
         *
         * Space complexity:
         * - O(1)
         *
         * @param index position to update
         * @param value value to store
         * @return nothing
         */
        public void update(int index, int value) {
            int pos = index + size;
            tree[pos] = value;
            pos >>= 1;
            while (pos > 0) {
                tree[pos] = Math.min(tree[pos << 1], tree[(pos << 1) | 1]);
                pos >>= 1;
            }
        }

        /**
         * Returns the minimum value in inclusive range [left, right].
         *
         * Time complexity:
         * - O(log n)
         *
         * Space complexity:
         * - O(1)
         *
         * @param left left endpoint inclusive
         * @param right right endpoint inclusive
         * @return minimum value in the range
         */
        public int query(int left, int right) {
            int l = left + size;
            int r = right + size;
            int ans = INF;

            while (l <= r) {
                if ((l & 1) == 1) {
                    ans = Math.min(ans, tree[l++]);
                }
                if ((r & 1) == 0) {
                    ans = Math.min(ans, tree[r--]);
                }
                l >>= 1;
                r >>= 1;
            }

            return ans;
        }
    }

    /**
     * Segment tree for range maximum query and point update.
     */
    static class MaxSegmentTree {
        private final int size;
        private final int[] tree;
        private static final int NEG_INF = Integer.MIN_VALUE;

        /**
         * Builds an empty max segment tree.
         *
         * Time complexity:
         * - O(n)
         *
         * Space complexity:
         * - O(n)
         *
         * @param n number of elements
         */
        MaxSegmentTree(int n) {
            int s = 1;
            while (s < n) {
                s <<= 1;
            }
            this.size = s;
            this.tree = new int[size << 1];
            Arrays.fill(tree, NEG_INF);
        }

        /**
         * Sets position index to value.
         *
         * Time complexity:
         * - O(log n)
         *
         * Space complexity:
         * - O(1)
         *
         * @param index position to update
         * @param value value to store
         * @return nothing
         */
        public void update(int index, int value) {
            int pos = index + size;
            tree[pos] = value;
            pos >>= 1;
            while (pos > 0) {
                tree[pos] = Math.max(tree[pos << 1], tree[(pos << 1) | 1]);
                pos >>= 1;
            }
        }

        /**
         * Returns the maximum value in inclusive range [left, right].
         *
         * Time complexity:
         * - O(log n)
         *
         * Space complexity:
         * - O(1)
         *
         * @param left left endpoint inclusive
         * @param right right endpoint inclusive
         * @return maximum value in the range
         */
        public int query(int left, int right) {
            int l = left + size;
            int r = right + size;
            int ans = NEG_INF;

            while (l <= r) {
                if ((l & 1) == 1) {
                    ans = Math.max(ans, tree[l++]);
                }
                if ((r & 1) == 0) {
                    ans = Math.max(ans, tree[r--]);
                }
                l >>= 1;
                r >>= 1;
            }

            return ans;
        }
    }
}