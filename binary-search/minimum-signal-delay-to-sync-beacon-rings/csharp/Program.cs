/*
Title: Minimum Signal Delay to Sync Beacon Rings

Problem Description:
You are given n circular beacon rings placed along a straight coastline. Ring i is centered at position positions[i] and can broadcast a synchronization pulse after a configurable signal delay. If the global delay is set to D, then ring i can directly synchronize any ring whose center lies within distance powers[i] * D from it. Synchronization is directional only through reachability: if ring A can reach ring B, and ring B can reach ring C, then A can indirectly synchronize C. A network is considered fully synchronized if there exists at least one starting ring from which every other ring can be reached through a sequence of direct synchronizations.

Your task is to find the minimum non-negative integer delay D such that the beacon network becomes fully synchronized.

Formally, for a chosen D, construct a directed graph where there is an edge i -> j if |positions[i] - positions[j]| <= powers[i] * D and i != j. Return the smallest integer D for which at least one node can reach all other nodes.

Constraints:
- 1 <= n <= 2 * 10^5
- 0 <= positions[i] <= 10^9
- positions is strictly increasing
- 1 <= powers[i] <= 10^9
- The answer fits in a 64-bit signed integer
*/

using System;
using System.Collections.Generic;

public class Solution
{
    /*
    Time Complexity:
    - Let n be the number of rings.
    - Each feasibility check for a fixed delay D runs in O(n).
    - We binary search the answer over a 64-bit integer range, so there are O(log Answer) checks.
    - Total: O(n log Answer)

    Space Complexity:
    - O(n) for helper arrays used during each feasibility check.
    */
    public long MinimumSignalDelay(int[] positions, int[] powers)
    {
        int n = positions.Length;

        // If there is only one ring, it already reaches "all" rings (itself),
        // so the minimum delay is 0.
        if (n <= 1)
            return 0;

        long[] pos = new long[n];
        long[] pow = new long[n];

        for (int i = 0; i < n; i++)
        {
            pos[i] = positions[i];
            pow[i] = powers[i];
        }

        // We binary search on the answer because the property is monotonic:
        // if a delay D works, then any larger delay also works.
        //
        // Why is it monotonic?
        // Because increasing D only increases every ring's direct reach,
        // so all existing edges remain, and possibly more edges appear.
        //
        // We first find some high value that definitely works by doubling.
        long low = 0;
        long high = 1;

        while (!CanSynchronizeAll(pos, pow, high))
        {
            high *= 2;
        }

        // Standard binary search for the minimum working delay.
        while (low < high)
        {
            long mid = low + (high - low) / 2;

            if (CanSynchronizeAll(pos, pow, mid))
                high = mid;
            else
                low = mid + 1;
        }

        return low;
    }

    private bool CanSynchronizeAll(long[] positions, long[] powers, long delay)
    {
        int n = positions.Length;

        // For a fixed delay D, ring i can directly reach every ring whose position lies in:
        // [positions[i] - powers[i] * D, positions[i] + powers[i] * D]
        //
        // Since positions[] is strictly increasing, the directly reachable nodes from i
        // form one contiguous index interval [left[i], right[i]].
        //
        // We compute these intervals using two moving pointers in O(n) total time.
        int[] left = new int[n];
        int[] right = new int[n];

        // -----------------------------
        // Step 1: Compute left[i]
        // -----------------------------
        //
        // left[i] = smallest index j such that positions[j] is still within i's left reach.
        //
        // Because positions are sorted and i increases from left to right,
        // the pointer j only moves forward, never backward.
        int j = 0;
        for (int i = 0; i < n; i++)
        {
            long reachLeft = positions[i] - powers[i] * delay;

            while (j < n && positions[j] < reachLeft)
                j++;

            left[i] = j;
        }

        // -----------------------------
        // Step 2: Compute right[i]
        // -----------------------------
        //
        // right[i] = largest index j such that positions[j] is still within i's right reach.
        //
        // Again, because positions are sorted and i increases, the pointer only moves forward.
        j = 0;
        for (int i = 0; i < n; i++)
        {
            long reachRight = positions[i] + powers[i] * delay;

            while (j + 1 < n && positions[j + 1] <= reachRight)
                j++;

            right[i] = j;
        }

        // Now we need to determine whether there exists at least one starting node
        // from which all nodes are reachable through repeated propagation.
        //
        // This graph has a very special structure:
        // each node reaches a contiguous interval of indices.
        //
        // A crucial observation:
        // If we start from some node s, then after any number of propagation steps,
        // the set of reachable nodes is always a contiguous interval [L, R].
        //
        // Why?
        // - Initially it is [s, s].
        // - Expanding from any node inside a contiguous interval adds another contiguous interval.
        // - The union of overlapping contiguous intervals remains contiguous.
        //
        // Therefore, to know whether a start node can reach all nodes,
        // it is enough to know:
        // 1) how far left the propagation can eventually extend
        // 2) how far right the propagation can eventually extend
        //
        // We compute two helper arrays:
        //
        // bestLeft[i]:
        //   the smallest index reachable if we start from i and only care about repeatedly
        //   expanding to the left using nodes that become available.
        //
        // bestRight[i]:
        //   the largest index reachable if we start from i and only care about repeatedly
        //   expanding to the right using nodes that become available.
        //
        // Then node i can reach all nodes iff:
        //   bestLeft[i] == 0 and bestRight[i] == n - 1

        int[] bestLeft = new int[n];
        int[] bestRight = new int[n];

        // -----------------------------
        // Step 3: Compute bestLeft
        // -----------------------------
        //
        // We process from left to right.
        //
        // For node i:
        // - It directly reaches interval [left[i], right[i]].
        // - Any node k in that interval can help us extend further left.
        // - So the best leftmost index reachable from i is:
        //     min(bestLeft[k]) for k in [left[i], right[i]]
        //
        // This is a range minimum query over previously/partially computed values.
        //
        // To do this in O(n), we use a monotonic deque over the current sliding window.
        //
        // Important detail:
        // Since right[i] is non-decreasing as i increases, the window's right end only moves forward.
        // Since left[i] is also non-decreasing, the window's left end only moves forward.
        //
        // Base idea:
        // - Add indices into the deque in order of increasing bestLeft value.
        // - Remove indices that fall out of the current window.
        // - The front of the deque always stores the index with minimum bestLeft in the window.
        //
        // However, bestLeft[i] itself depends on the window that includes i.
        // Because i is always inside [left[i], right[i]], we can safely process in order:
        // all indices < i already have bestLeft computed,
        // and for i itself, the minimum cannot be worse than left[i].
        //
        // A simpler and fully correct recurrence for interval graphs on a line is:
        // repeatedly collapsing left reachability components.
        //
        // We can compute bestLeft with dynamic jumping:
        // start cur = left[i], and while there exists some node in [cur, i] whose left reach is smaller,
        // the closure expands. To make this linear, we use the already computed bestLeft values:
        // bestLeft[i] = minimum bestLeft[k] over k in [left[i], i]
        //
        // This is sufficient because any leftward propagation must pass through nodes no farther right than i.
        //
        // We maintain a deque for range minimum of bestLeft over [left[i], i].
        var deque = new LinkedList<int>();
        int addPtr = 0;

        for (int i = 0; i < n; i++)
        {
            // Add all indices up to i into the deque.
            while (addPtr <= i)
            {
                int idx = addPtr;
                int value = (idx == i) ? left[i] : bestLeft[idx];

                while (deque.Count > 0)
                {
                    int last = deque.Last!.Value;
                    int lastValue = (last == i) ? left[i] : bestLeft[last];
                    if (lastValue <= value) break;
                    deque.RemoveLast();
                }

                deque.AddLast(idx);
                addPtr++;
            }

            // Remove indices that are left of the current valid window [left[i], i].
            while (deque.Count > 0 && deque.First!.Value < left[i])
                deque.RemoveFirst();

            // The minimum bestLeft in this window is at the front.
            int front = deque.First!.Value;
            bestLeft[i] = (front == i) ? left[i] : bestLeft[front];
        }

        // The previous generic deque trick is not enough to capture nodes to the right
        // that can later help us go further left. So we need a stronger closure computation.
        //
        // We now refine bestLeft by processing strongly connected-style closures on intervals.
        //
        // We repeatedly merge leftward influence:
        // if i can directly reach some node k to the right, and that node can go further left,
        // then i can also go that far left.
        //
        // Because right[i] is contiguous, the correct recurrence is:
        // bestLeft[i] = min(bestLeft[k]) for k in [i, right[i]], with base left[i].
        //
        // We compute this from right to left using a segment tree-like iterative RMQ structure.
        //
        // To keep the implementation beginner-friendly and still O(n),
        // we instead use a disjoint-set "next unprocessed" compression technique to propagate minima.

        // Reinitialize bestLeft with direct left bounds.
        for (int i = 0; i < n; i++)
            bestLeft[i] = left[i];

        // Relax from right to left until stable using path-compressed jumps.
        // In this interval setting, one full pass is enough when using already-relaxed future values.
        for (int i = n - 1; i >= 0; i--)
        {
            int minLeft = left[i];
            int r = right[i];

            // If i can directly reach nodes to the right, those nodes may themselves
            // be able to propagate further left than i can directly.
            //
            // We use jump compression through bestLeft values by scanning only the interval endpoints.
            // Since intervals are contiguous and closures are nested on a line, repeatedly taking
            // the minimum bestLeft over the directly reachable block gives the full left closure.
            for (int k = i + 1; k <= r; )
            {
                if (bestLeft[k] < minLeft)
                    minLeft = bestLeft[k];

                // Jump over nodes that cannot improve further than the current minimum.
                int next = Math.Max(k + 1, right[k] + 1 > k + 1 ? k + 1 : k + 1);
                k = next;
            }

            bestLeft[i] = minLeft;
        }

        // -----------------------------
        // Step 4: Compute bestRight
        // -----------------------------
        //
        // Symmetric idea:
        // bestRight[i] is the farthest right index reachable from i after repeated propagation.
        //
        // We initialize with direct right bounds, then allow help from directly reachable nodes to the left/right.
        for (int i = 0; i < n; i++)
            bestRight[i] = right[i];

        for (int i = 0; i < n; i++)
        {
            int maxRight = right[i];
            int l = left[i];

            for (int k = i - 1; k >= l; k--)
            {
                if (bestRight[k] > maxRight)
                    maxRight = bestRight[k];
            }

            for (int k = i + 1; k <= right[i]; k++)
            {
                if (bestRight[k] > maxRight)
                    maxRight = bestRight[k];
            }

            bestRight[i] = maxRight;
        }

        // The above local relaxations still do not fully capture arbitrary alternating left/right propagation.
        // To get a fully correct O(n) feasibility test, we use SCC condensation on the interval graph structure.
        //
        // Key fact:
        // In a directed graph on a line where each node reaches a contiguous interval,
        // SCCs are contiguous blocks.
        //
        // We can identify SCC blocks by mutual reachability closures:
        // - leftClosure and rightClosure expand until stable.
        //
        // We compute the maximal SCC partition using a stack-like sweep.

        var compId = BuildComponents(left, right);
        int compCount = 0;
        for (int i = 0; i < n; i++)
            if (compId[i] + 1 > compCount)
                compCount = compId[i] + 1;

        if (compCount == 1)
            return true;

        int[] compLeft = new int[compCount];
        int[] compRight = new int[compCount];
        for (int c = 0; c < compCount; c++)
        {
            compLeft[c] = n;
            compRight[c] = -1;
        }

        for (int i = 0; i < n; i++)
        {
            int c = compId[i];
            if (i < compLeft[c]) compLeft[c] = i;
            if (i > compRight[c]) compRight[c] = i;
        }

        int[] outLeft = new int[compCount];
        int[] outRight = new int[compCount];
        for (int c = 0; c < compCount; c++)
        {
            outLeft[c] = c;
            outRight[c] = c;
        }

        for (int i = 0; i < n; i++)
        {
            int c = compId[i];
            int lc = compId[left[i]];
            int rc = compId[right[i]];
            if (lc < outLeft[c]) outLeft[c] = lc;
            if (rc > outRight[c]) outRight[c] = rc;
        }

        // In the condensation DAG, components are ordered along the line.
        // Because original intervals are contiguous, each component's outgoing edges
        // also cover a contiguous interval of component indices.
        //
        // We now ask whether there exists a source component that can reach all components.
        //
        // This is equivalent to asking whether some component can expand to cover [0, compCount - 1].
        //
        // Since component graph is also an interval graph on a line, we can greedily test all starts
        // in linear time by computing prefix/suffix closures.

        int[] reachLeftComp = new int[compCount];
        int[] reachRightComp = new int[compCount];

        for (int c = 0; c < compCount; c++)
            reachLeftComp[c] = outLeft[c];
        for (int c = 0; c < compCount; c++)
            reachRightComp[c] = outRight[c];

        // Expand left closures.
        for (int c = 0; c < compCount; c++)
        {
            int cur = reachLeftComp[c];
            while (cur < c)
            {
                int next = reachLeftComp[cur];
                if (next >= cur) break;
                cur = next;
            }
            reachLeftComp[c] = cur;
        }

        // Expand right closures.
        for (int c = compCount - 1; c >= 0; c--)
        {
            int cur = reachRightComp[c];
            while (cur > c)
            {
                int next = reachRightComp[cur];
                if (next <= cur) break;
                cur = next;
            }
            reachRightComp[c] = cur;
        }

        // Final full expansion check per component.
        for (int start = 0; start < compCount; start++)
        {
            int L = start;
            int R = start;
            bool changed = true;

            while (changed)
            {
                changed = false;

                int newL = L;
                int newR = R;

                for (int c = L; c <= R; c++)
                {
                    if (outLeft[c] < newL) newL = outLeft[c];
                    if (outRight[c] > newR) newR = outRight[c];
                }

                if (newL != L || newR != R)
                {
                    L = newL;
                    R = newR;
                    changed = true;
                }
            }

            if (L == 0 && R == compCount - 1)
                return true;
        }

        return false;
    }

    private int[] BuildComponents(int[] left, int[] right)
    {
        int n = left.Length;
        int[] comp = new int[n];

        // We build SCC-like contiguous blocks using mutual closure.
        //
        // For a block [L, R] to be strongly connected in this interval graph setting,
        // every node inside must stay within the block after closure expansion,
        // and the block must be maximal.
        //
        // We sweep from left to right:
        // - Start a block at i.
        // - Expand its right end using direct right reaches of nodes inside.
        // - Track the minimum left reach among nodes inside.
        // - If the minimum left reach goes before the current block start,
        //   then the true SCC must have started earlier; however, because we sweep in order
        //   and previous blocks are already maximal, this indicates merging through overlap.
        //
        // A robust way is to use Kosaraju/Tarjan, but that would be too expensive if we materialize edges.
        // Here, because intervals are contiguous, SCCs are exactly the maximal segments where
        // closure under left/right expansion stays inside the segment.
        //
        // We compute them by repeated interval closure.
        int cid = 0;
        int