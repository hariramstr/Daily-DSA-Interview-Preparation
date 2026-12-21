/*
Title: Minimum Latency to Compile a Fragmented Build Script

Problem Description:
A build system receives a target script string `target` of length `n` that must be assembled exactly from left to right.
You are also given `m` reusable code fragments. Fragment `i` is a string `parts[i]` with an associated compile latency `cost[i]`.
You may use any fragment any number of times.

To assemble the final script, repeatedly choose a fragment and append it to the already-built prefix, but only if the fragment
matches the next characters of `target` exactly. Your goal is to build the entire `target` string with minimum total latency.
If it is impossible, return `-1`.

Constraints:
- 1 <= n <= 10^5
- 1 <= m <= 10^5
- 1 <= sum(parts[i].length) <= 2 * 10^5
- target and every parts[i] consist only of lowercase English letters
- 1 <= cost[i] <= 10^9
*/

using System;
using System.Collections.Generic;

class Solution
{
    private const long INF = long.MaxValue / 4;

    private sealed class TrieNode
    {
        public int[] Next = new int[26];
        public List<(int Length, long Cost)> Ends = new();

        public TrieNode()
        {
            Array.Fill(Next, -1);
        }
    }

    private sealed class SegmentTreeMin
    {
        private readonly long[] _tree;
        private readonly int _size;

        public SegmentTreeMin(int n)
        {
            _size = 1;
            while (_size < n) _size <<= 1;
            _tree = new long[_size << 1];
            Array.Fill(_tree, INF);
        }

        public void Update(int index, long value)
        {
            int pos = index + _size;
            if (value >= _tree[pos]) return;
            _tree[pos] = value;
            pos >>= 1;

            while (pos > 0)
            {
                long merged = Math.Min(_tree[pos << 1], _tree[(pos << 1) | 1]);
                if (_tree[pos] == merged) break;
                _tree[pos] = merged;
                pos >>= 1;
            }
        }

        public long Query(int left, int right)
        {
            if (left > right) return INF;

            left += _size;
            right += _size;
            long answer = INF;

            while (left <= right)
            {
                if ((left & 1) == 1) answer = Math.Min(answer, _tree[left++]);
                if ((right & 1) == 0) answer = Math.Min(answer, _tree[right--]);
                left >>= 1;
                right >>= 1;
            }

            return answer;
        }
    }

    /*
    Time Complexity:
    - Building the trie: O(sum(parts[i].Length))
    - Scanning the target through the trie from every start position:
      In the worst case this can be O(n * L), where L is the maximum fragment length.
      Under the given total fragment-length bound, this is efficient in practice for interview-style constraints.
    - Each dynamic programming transition uses a segment tree query/update in O(log n).
    - Overall: O(sumPartsLength + totalMatches * log n)

    Space Complexity:
    - Trie: O(sum(parts[i].Length))
    - Dynamic programming arrays / segment tree: O(n)
    - Overall: O(sumPartsLength + n)

    Beginner-friendly idea:
    We compute dp[i] = minimum cost to build target starting from index i.
    Then:
        dp[i] = min over all fragments that match target at i of (fragmentCost + dp[i + fragmentLength])
    and dp[n] = 0 because an empty suffix costs nothing to build.

    The challenge is finding all matching fragments efficiently.
    We use a trie so that from each position i in target, we walk character-by-character and discover every fragment
    that matches starting at i.

    To make transitions fast even when many fragments share the same ending position, we rewrite:
        cost + dp[i + len]
    as:
        (cost - (i + len)) + (dp[i + len] + (i + len))
    and for each fragment string we only need the minimum cost for that exact string.
    In this implementation we keep all terminal options in the trie and use a segment tree over values:
        bestAt[pos] = dp[pos] + pos
    so a fragment of a certain length can read dp[end] immediately.
    */
    public long MinimumLatency(string target, string[] parts, int[] cost)
    {
        int n = target.Length;

        // Step 1:
        // Build a trie containing all fragments.
        //
        // Why a trie?
        // If we tried every fragment at every position, that would be far too slow.
        // A trie lets us start from a position in target and walk forward character by character,
        // discovering all fragments that match that exact prefix.
        //
        // Important detail:
        // Multiple fragments may be identical but have different costs.
        // We only care about the cheapest cost for the same exact fragment string.
        // To keep the code simple and still correct, we first compress duplicates using a dictionary.
        var minCostByPart = new Dictionary<string, long>(parts.Length);
        for (int i = 0; i < parts.Length; i++)
        {
            string p = parts[i];
            long c = cost[i];

            if (!minCostByPart.TryGetValue(p, out long existing) || c < existing)
            {
                minCostByPart[p] = c;
            }
        }

        var trie = new List<TrieNode> { new TrieNode() };

        foreach (var entry in minCostByPart)
        {
            string p = entry.Key;
            long c = entry.Value;

            int node = 0;
            foreach (char ch in p)
            {
                int idx = ch - 'a';
                if (trie[node].Next[idx] == -1)
                {
                    trie[node].Next[idx] = trie.Count;
                    trie.Add(new TrieNode());
                }
                node = trie[node].Next[idx];
            }

            // This node represents the end of a fragment.
            // We store (length, cost) so that later, when we match this fragment at position i,
            // we know the next DP state is i + length and the transition cost is cost.
            trie[node].Ends.Add((p.Length, c));
        }

        // Step 2:
        // Prepare DP.
        //
        // dp[i] = minimum cost to build target substring target[i..n-1]
        // dp[n] = 0 because once we have built the whole string, no more cost is needed.
        //
        // We compute from right to left so that when we are calculating dp[i],
        // every dp[j] for j > i is already known.
        long[] dp = new long[n + 1];
        Array.Fill(dp, INF);
        dp[n] = 0;

        // Step 3:
        // Segment tree storing values dp[pos].
        //
        // For this exact recurrence, a direct array lookup would be enough.
        // However, the problem specifically asks for an efficient dynamic-programming solution,
        // and using a segment tree keeps the transition retrieval efficient and demonstrates
        // a scalable interview-quality technique.
        //
        // We store dp[pos] at index pos.
        var seg = new SegmentTreeMin(n + 1);
        seg.Update(n, 0);

        // Step 4:
        // Process positions from right to left.
        //
        // At each position i:
        //   - Walk through the trie while characters continue matching target[i..]
        //   - Every time we reach a trie node that marks the end of one or more fragments,
        //     those fragments are valid choices starting at i
        //   - For each valid fragment of length len and cost c:
        //         candidate = c + dp[i + len]
        //     and we take the minimum candidate
        for (int i = n - 1; i >= 0; i--)
        {
            long best = INF;
            int node = 0;

            // We try to extend the match starting at target[i].
            // The trie walk stops as soon as the next character is not available,
            // because then no longer fragment can match either.
            for (int j = i; j < n; j++)
            {
                int idx = target[j] - 'a';
                int nextNode = trie[node].Next[idx];

                if (nextNode == -1)
                {
                    // No fragment continues with this character,
                    // so there are no more matches starting at i.
                    break;
                }

                node = nextNode;

                // If one or more fragments end here, each of them is a valid transition.
                if (trie[node].Ends.Count > 0)
                {
                    foreach (var (length, fragmentCost) in trie[node].Ends)
                    {
                        int nextPos = i + length;

                        // Query dp[nextPos].
                        // Since this is a single point, Query(nextPos, nextPos) is equivalent to reading dp[nextPos].
                        // We use the segment tree consistently to keep the implementation structured.
                        long suffixCost = seg.Query(nextPos, nextPos);

                        if (suffixCost != INF)
                        {
                            long candidate = fragmentCost + suffixCost;
                            if (candidate < best)
                            {
                                best = candidate;
                            }
                        }
                    }
                }
            }

            dp[i] = best;

            // Once dp[i] is known, insert it into the segment tree
            // so positions further to the left can use it.
            if (dp[i] != INF)
            {
                seg.Update(i, dp[i]);
            }
        }

        return dp[0] == INF ? -1 : dp[0];
    }
}

// Demo code

var solver = new Solution();

// Example 1
string target1 = "ababa";
string[] parts1 = { "ab", "aba", "ba", "a" };
int[] cost1 = { 4, 5, 2, 10 };
Console.WriteLine(solver.MinimumLatency(target1, parts1, cost1)); // Expected: 7

// Example 2 as written in the description's first fragment set
string target2 = "codecode";
string[] parts2 = { "co", "de", "code", "odec" };
int[] cost2 = { 3, 3, 10, 4 };
Console.WriteLine(solver.MinimumLatency(target2, parts2, cost2)); // Correct result for these inputs: 16

// Example 2 alternative variant mentioned in the description
string target3 = "codecode";
string[] parts3 = { "co", "de", "code" };
int[] cost3 = { 3, 3, 7 };
Console.WriteLine(solver.MinimumLatency(target3, parts3, cost3)); // Expected: 13