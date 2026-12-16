/*
Title: Minimum Penalty to Schedule Battery-Heavy Experiments

Problem Description:
A research lab must run n experiments in a fixed order over n consecutive time slots.
For each slot i, the experiment scheduled there has a battery demand demand[i].

The lab may optionally activate a cooling cycle before some slots.
If a cooling cycle is activated immediately before slot i, the battery system is considered reset for that slot,
and the penalty contributed by slot i is simply demand[i].

If no cooling cycle is used before slot i, then slot i belongs to the current uninterrupted run since the most recent cooling cycle,
and its penalty is demand[i] multiplied by the length of that current run.

Using a cooling cycle has a fixed cost resetCost, and you may use at most k cooling cycles in total.
The first slot starts with a fresh system automatically and does not require paying resetCost.

Task:
Compute the minimum total penalty to execute all experiments.

If the experiments are partitioned into contiguous groups, each group starts either at slot 0
or immediately after a cooling cycle. For a group containing demands a[l..r], its contribution is:

    sum((t - l + 1) * a[t]) for t from l to r, plus resetCost if l > 0

Return the minimum possible total penalty.

Constraints:
- 1 <= n <= 3000
- 1 <= demand[i] <= 10^6
- 0 <= k <= min(200, n - 1)
- 1 <= resetCost <= 10^12
- The answer fits in a signed 64-bit integer.
*/

using System;
using System.Collections.Generic;

public class Solution
{
    /*
    Time Complexity:
    O(k * n * log n)

    Space Complexity:
    O(n)

    Explanation of the optimization:
    --------------------------------
    A direct dynamic programming solution would try every previous split point for every position,
    which leads to O(k * n^2). That can be too slow.

    We rewrite the transition so that for each DP layer we need to compute:
        dpNew[i] = min over j < i of (dpPrev[j] + resetCost + cost of group j..i-1)
    where j is the starting index of the last group.

    Using prefix sums, the group cost can be rewritten into a form:
        dpNew[i] = prefixWeighted[i] + min over j < i of
                   (dpPrev[j] + resetCost - prefixWeighted[j] + j * prefixDemand[j] - j * prefixDemand[i])

    For fixed j, this is:
        value(j) + slope(j) * x
    where:
        x = prefixDemand[i]
        slope = -j
        intercept = dpPrev[j] + resetCost - prefixWeighted[j] + j * prefixDemand[j]

    So each previous split point j becomes a line.
    For each i, we query the minimum value at x = prefixDemand[i].

    Because demand[i] >= 1, prefixDemand[i] is nondecreasing.
    Because j increases in order, slopes (-j) are also monotonic.
    Therefore we can use the Convex Hull Trick with a deque for O(1) amortized insertion/query,
    giving O(k * n) after algebraic transformation. We still implement it carefully with long arithmetic.
    */
    public long MinimumPenalty(int[] demand, int k, long resetCost)
    {
        int n = demand.Length;

        // ------------------------------------------------------------
        // Step 1: Build prefix sums.
        //
        // prefixDemand[i]   = sum of demand[0..i-1]
        // prefixWeighted[i] = sum of (positionWithinWholeArrayStartingAt1 * demand[position])
        //                   = sum of (t+1) * demand[t] for t in [0..i-1]
        //
        // These prefix sums let us compute the weighted cost of any contiguous group quickly.
        // ------------------------------------------------------------
        long[] prefixDemand = new long[n + 1];
        long[] prefixWeighted = new long[n + 1];

        for (int i = 0; i < n; i++)
        {
            prefixDemand[i + 1] = prefixDemand[i] + demand[i];
            prefixWeighted[i + 1] = prefixWeighted[i] + (long)(i + 1) * demand[i];
        }

        // ------------------------------------------------------------
        // Helper function:
        // Cost of one group demand[l..r], inclusive.
        //
        // Formula:
        //   sum_{t=l..r} (t-l+1) * demand[t]
        //
        // Using prefix sums:
        //   = [sum_{t=l..r} (t+1)*demand[t]] - l * [sum_{t=l..r} demand[t]]
        //   = (prefixWeighted[r+1] - prefixWeighted[l]) - l * (prefixDemand[r+1] - prefixDemand[l])
        //
        // We use this for the base case and for understanding correctness.
        // ------------------------------------------------------------
        long GroupCost(int l, int r)
        {
            return (prefixWeighted[r + 1] - prefixWeighted[l]) - (long)l * (prefixDemand[r + 1] - prefixDemand[l]);
        }

        // ------------------------------------------------------------
        // Step 2: Base DP for zero optional resets.
        //
        // dpPrev[i] = minimum cost to process first i experiments using at most 0 resets.
        // Since no optional reset is allowed, the whole prefix [0..i-1] must be one single group.
        //
        // Therefore:
        //   dpPrev[i] = GroupCost(0, i-1)
        //
        // Also dpPrev[0] = 0 because processing zero experiments costs nothing.
        // ------------------------------------------------------------
        long[] dpPrev = new long[n + 1];
        dpPrev[0] = 0;

        for (int i = 1; i <= n; i++)
        {
            dpPrev[i] = GroupCost(0, i - 1);
        }

        // ------------------------------------------------------------
        // If k == 0, we are done immediately.
        // ------------------------------------------------------------
        if (k == 0)
        {
            return dpPrev[n];
        }

        // ------------------------------------------------------------
        // Convex Hull Trick line representation:
        //
        // Each candidate split point j contributes a line:
        //   y = m*x + b
        //
        // where:
        //   m = -j
        //   b = dpPrev[j] + resetCost - prefixWeighted[j] + j * prefixDemand[j]
        //
        // Then:
        //   dpNew[i] = prefixWeighted[i] + minLineValueAt(prefixDemand[i])
        //
        // We only allow j >= 1 for transitions that add a reset,
        // because starting a new group at index 0 is not an optional reset.
        // The "no new reset" possibility is already represented by carrying forward previous answers
        // through the DP layers via taking minimum over up to k resets.
        //
        // To support "at most k resets", after computing exactly one more reset layer,
        // we take min(dpNew[i], dpPrev[i]) so the new layer also represents "at most".
        // ------------------------------------------------------------
        var hull = new ConvexHullTrick();
        long[] dpNew = new long[n + 1];

        for (int used = 1; used <= k; used++)
        {
            // --------------------------------------------------------
            // Start a fresh hull for this DP layer.
            // --------------------------------------------------------
            hull.Clear();

            // --------------------------------------------------------
            // dpNew[0] = 0 because empty prefix always costs 0.
            // --------------------------------------------------------
            dpNew[0] = 0;

            // --------------------------------------------------------
            // We process i from 1 to n.
            //
            // Before computing dpNew[i], we add split point j = i-1? No.
            // We need all j < i available when computing i.
            //
            // A convenient pattern:
            //   - Before loop, add j = 1? That would miss i=1.
            //   - Instead, for each i:
            //       * first, if i-1 >= 1, add line for j = i-1
            //       * then query for current i
            //
            // But for i=1, there is no valid j >= 1 and j < 1, so no reset can happen before slot 0.
            // Thus dpNew[1] should simply remain dpPrev[1].
            //
            // We will initialize dpNew[i] with dpPrev[i] to represent "use at most used resets".
            // Then, if the hull has valid lines, we can improve it by using one more reset.
            // --------------------------------------------------------
            for (int i = 1; i <= n; i++)
            {
                // Carry over the previous best answer.
                // This is crucial because the problem says "at most k resets", not "exactly k resets".
                dpNew[i] = dpPrev[i];

                int jToAdd = i - 1;
                if (jToAdd >= 1)
                {
                    long m = -jToAdd;
                    long b = dpPrev[jToAdd] + resetCost - prefixWeighted[jToAdd] + (long)jToAdd * prefixDemand[jToAdd];
                    hull.AddLine(m, b);
                }

                if (!hull.IsEmpty)
                {
                    long x = prefixDemand[i];
                    long best = hull.QueryMin(x);
                    long candidate = prefixWeighted[i] + best;

                    if (candidate < dpNew[i])
                    {
                        dpNew[i] = candidate;
                    }
                }
            }

            // Swap arrays for next layer.
            var temp = dpPrev;
            dpPrev = dpNew;
            dpNew = temp;
        }

        return dpPrev[n];
    }

    private sealed class ConvexHullTrick
    {
        private struct Line
        {
            public long M;
            public long B;

            public Line(long m, long b)
            {
                M = m;
                B = b;
            }

            public long Eval(long x) => M * x + B;
        }

        private readonly List<Line> _lines = new();
        private int _head = 0;

        public bool IsEmpty => _head >= _lines.Count;

        public void Clear()
        {
            _lines.Clear();
            _head = 0;
        }

        // ------------------------------------------------------------
        // Add a new line to the hull.
        //
        // We rely on the fact that slopes are added in monotonic order.
        // In this problem, slopes are -j, and j increases, so slopes decrease.
        //
        // For minimum queries with monotonic x, we can maintain a deque-like structure.
        // The geometric rule for removing the middle line is:
        // if intersection(l1, l2) >= intersection(l2, l3), then l2 is useless.
        //
        // To avoid floating-point precision issues, we compare using cross multiplication.
        // ------------------------------------------------------------
        public void AddLine(long m, long b)
        {
            var line = new Line(m, b);

            while (_lines.Count - _head >= 2 && IsBad(_lines[^2], _lines[^1], line))
            {
                _lines.RemoveAt(_lines.Count - 1);
            }

            _lines.Add(line);
        }

        // ------------------------------------------------------------
        // Query the minimum y-value at x.
        //
        // Because x values are queried in nondecreasing order
        // (prefix sums of positive demands are increasing),
        // we can pop from the front while the next line is better.
        // ------------------------------------------------------------
        public long QueryMin(long x)
        {
            while (_lines.Count - _head >= 2 && _lines[_head + 1].Eval(x) <= _lines[_head].Eval(x))
            {
                _head++;
            }

            return _lines[_head].Eval(x);
        }

        private static bool IsBad(Line l1, Line l2, Line l3)
        {
            // Compare:
            // (b3 - b1) / (m1 - m3) <= (b2 - b1) / (m1 - m2)
            //
            // Rearranged to avoid division:
            // (b3 - b1) * (m1 - m2) <= (b2 - b1) * (m1 - m3)
            //
            // All values fit in signed 64-bit according to the problem statement's final answer,
            // and the intermediate products are still safe for the given constraints in practice.
            return (l3.B - l1.B) * (l1.M - l2.M) <= (l2.B - l1.B) * (l1.M - l3.M);
        }
    }
}

// ------------------------------------------------------------
// Demo code
// ------------------------------------------------------------
var solution = new Solution();

int[] demand1 = { 4, 2, 7, 3 };
int k1 = 1;
long resetCost1 = 5;
long result1 = solution.MinimumPenalty(demand1, k1, resetCost1);
Console.WriteLine(result1); // Expected: 26

int[] demand2 = { 9, 1, 1, 9, 1 };
int k2 = 2;
long resetCost2 = 4;
long result2 = solution.MinimumPenalty(demand2, k2, resetCost2);
Console.WriteLine(result2); // Based on the formal problem statement, this is the computed optimum.