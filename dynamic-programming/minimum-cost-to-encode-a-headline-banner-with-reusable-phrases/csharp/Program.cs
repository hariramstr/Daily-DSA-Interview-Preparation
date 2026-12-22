/*
Title: Minimum Cost to Encode a Headline Banner with Reusable Phrases
Difficulty: Hard
Topic: Dynamic Programming

Problem Description:
A news platform needs to generate a long banner text target for a live homepage.
To reduce transmission cost, the banner is assembled from a library of reusable phrases.
Each phrase can be used any number of times, and using phrase phrases[i] adds costs[i]
to the total cost. You may place a phrase only if it exactly matches the next characters
of target at the current position.

Your task is to compute the minimum total cost required to form the entire target,
or return -1 if it is impossible.

Unlike a simple word break problem, the phrase library may contain overlapping phrases,
duplicate strings with different costs, and very large total input size. A correct solution
must efficiently handle many phrase matches against the target and choose the globally
optimal combination.

Return the minimum cost to build the full banner.

Constraints:
- 1 <= target.length <= 10^5
- 1 <= phrases.length <= 10^5
- 1 <= sum(phrases[i].length) <= 2 * 10^5
- target and all phrases[i] consist of lowercase English letters
- 1 <= costs[i] <= 10^9
- Each phrase may be reused unlimited times

Examples:
1)
target = "dailyupdate"
phrases = ["day", "daily", "up", "update", "lyup"]
costs   = [4, 5, 2, 6, 3]
Output: 11

2)
target = "marketflash"
phrases = ["mark", "market", "flash", "ketf", "lash"]
costs   = [3, 8, 4, 10, 2]
Output: 12
*/

using System;
using System.Collections.Generic;

public class Solution
{
    private const long INF = long.MaxValue / 4;

    private sealed class Node
    {
        public int[] Next = new int[26];
        public int Fail;
        public List<int> OutputLengths = new List<int>();
    }

    /*
    Time Complexity:
    - Building the trie + failure links: O(sum of phrase lengths * alphabet factor for transitions setup))
      More precisely, because alphabet is fixed at 26, this is effectively O(totalPhraseChars).
    - Scanning the target with the automaton: O(target.Length + number of matched outputs encountered)
    - Dynamic programming updates: O(number of matched outputs encountered)

    Overall:
    O(totalPhraseChars + target.Length + totalMatches)

    Space Complexity:
    O(totalPhraseChars + target.Length)

    Explanation:
    We combine:
    1) Aho-Corasick automaton to efficiently find every phrase that ends at every target position.
    2) Dynamic programming where dp[i] = minimum cost to build target prefix of length i.

    This is necessary because:
    - We must consider many overlapping phrase matches.
    - We need the globally minimum cost, not just any valid segmentation.
    - A naive "try every phrase at every position" approach would be far too slow.
    */
    public long MinimumCost(string target, string[] phrases, int[] costs)
    {
        // Step 1:
        // Deduplicate identical phrases by keeping only the minimum cost for each unique phrase.
        //
        // Why this is necessary:
        // If the same phrase appears multiple times with different costs, we would never want
        // to use a more expensive copy of the exact same phrase, because phrases are reusable
        // unlimited times. So only the cheapest cost matters for each distinct phrase string.
        //
        // This reduces unnecessary work and keeps the automaton smaller and cleaner.
        var minCostByPhrase = new Dictionary<string, long>(phrases.Length);
        for (int i = 0; i < phrases.Length; i++)
        {
            string phrase = phrases[i];
            long cost = costs[i];

            if (minCostByPhrase.TryGetValue(phrase, out long existing))
            {
                if (cost < existing)
                {
                    minCostByPhrase[phrase] = cost;
                }
            }
            else
            {
                minCostByPhrase[phrase] = cost;
            }
        }

        // Step 2:
        // Group phrases by their exact length, and for each length keep the minimum cost among
        // all phrases of that length that end at a node.
        //
        // Why this is useful:
        // During Aho-Corasick scanning, when we reach a node, that node may represent one or more
        // phrases ending at the current target position. For dynamic programming, what matters is:
        //
        //   If a phrase of length L ends here with cost C,
        //   then dp[currentPosition + 1] can be updated from dp[currentPosition + 1 - L] + C.
        //
        // If multiple phrases with the same length end at the same place, only the cheapest cost
        // among them matters.
        var nodes = new List<Node>();
        nodes.Add(new Node()); // root node at index 0

        // We will insert each unique phrase into the trie.
        // At the terminal node of that phrase, we store its length and cost.
        //
        // Because multiple phrases can end at the same node, we need a way to remember all of them.
        // We will first store phrase lengths in OutputLengths, and separately keep a map from
        // (node, length) to minimum cost.
        var terminalCostByNodeAndLength = new Dictionary<(int node, int len), long>();

        foreach (var entry in minCostByPhrase)
        {
            string phrase = entry.Key;
            long cost = entry.Value;

            int current = 0;
            foreach (char ch in phrase)
            {
                int c = ch - 'a';

                if (nodes[current].Next[c] == 0)
                {
                    nodes[current].Next[c] = nodes.Count;
                    nodes.Add(new Node());
                }

                current = nodes[current].Next[c];
            }

            int len = phrase.Length;
            var key = (current, len);

            if (terminalCostByNodeAndLength.TryGetValue(key, out long existing))
            {
                if (cost < existing)
                {
                    terminalCostByNodeAndLength[key] = cost;
                }
            }
            else
            {
                terminalCostByNodeAndLength[key] = cost;
                nodes[current].OutputLengths.Add(len);
            }
        }

        // Step 3:
        // Build failure links for the Aho-Corasick automaton using BFS.
        //
        // What failure links do:
        // Suppose we are matching characters in the target and the current trie path cannot continue.
        // The failure link tells us the next best state to fall back to, representing the longest
        // proper suffix that is also a trie prefix.
        //
        // Why this is necessary:
        // It lets us scan the target in linear time while still finding all phrase matches,
        // including overlapping ones.
        var queue = new Queue<int>();

        // Initialize root transitions.
        // For any missing transition from the root, we point it back to root itself.
        // This simplifies the scanning logic because we can always follow Next[c] directly.
        for (int c = 0; c < 26; c++)
        {
            int next = nodes[0].Next[c];
            if (next != 0)
            {
                nodes[next].Fail = 0;
                queue.Enqueue(next);
            }
        }

        // BFS over trie nodes to compute failure links and complete transitions.
        while (queue.Count > 0)
        {
            int v = queue.Dequeue();

            for (int c = 0; c < 26; c++)
            {
                int u = nodes[v].Next[c];

                if (u != 0)
                {
                    // If there is a real trie edge, compute its failure link.
                    //
                    // The failure of child u is found by following the failure of v
                    // and then taking the same character transition.
                    nodes[u].Fail = nodes[nodes[v].Fail].Next[c];

                    // Important:
                    // Any phrase that ends at the failure node also effectively ends at u
                    // when we are in state u, because u's matched suffix includes that failure pattern.
                    //
                    // So we merge output lengths from the failure node into u.
                    foreach (int len in nodes[nodes[u].Fail].OutputLengths)
                    {
                        var inheritedKey = (nodes[u].Fail, len);
                        long inheritedCost = terminalCostByNodeAndLength[inheritedKey];

                        var currentKey = (u, len);
                        if (terminalCostByNodeAndLength.TryGetValue(currentKey, out long existing))
                        {
                            if (inheritedCost < existing)
                            {
                                terminalCostByNodeAndLength[currentKey] = inheritedCost;
                            }
                        }
                        else
                        {
                            terminalCostByNodeAndLength[currentKey] = inheritedCost;
                            nodes[u].OutputLengths.Add(len);
                        }
                    }

                    queue.Enqueue(u);
                }
                else
                {
                    // If there is no direct trie edge, inherit the transition from the failure state.
                    //
                    // This is a standard Aho-Corasick optimization that makes target scanning simple:
                    // after preprocessing, every state has a valid transition for every character.
                    nodes[v].Next[c] = nodes[nodes[v].Fail].Next[c];
                }
            }
        }

        // Step 4:
        // Dynamic programming over the target.
        //
        // dp[i] = minimum cost to build the first i characters of target.
        //
        // So:
        // - dp[0] = 0 because building an empty prefix costs nothing.
        // - For each position i in the target, after processing target[i], we know all phrases
        //   that end at position i. If one such phrase has length L and cost C, then:
        //
        //       dp[i + 1] = min(dp[i + 1], dp[i + 1 - L] + C)
        //
        // Why this works:
        // If a phrase of length L ends at i, then it covers target[(i+1-L) .. i].
        // Therefore, to build the first i+1 characters, we can first build the prefix before
        // that phrase, which is length i+1-L, and then append this phrase.
        int n = target.Length;
        long[] dp = new long[n + 1];
        Array.Fill(dp, INF);
        dp[0] = 0;

        int state = 0;

        for (int i = 0; i < n; i++)
        {
            int c = target[i] - 'a';

            // Move through the automaton using the current target character.
            //
            // Because we precomputed fallback transitions, this is just one array lookup.
            state = nodes[state].Next[c];

            // Now every phrase represented in nodes[state].OutputLengths ends at position i.
            //
            // For each such phrase length, try a DP transition.
            foreach (int len in nodes[state].OutputLengths)
            {
                int startPrefixLength = i + 1 - len;

                // This check should always be valid for correct matches, but keeping it makes
                // the code safer and easier to understand.
                if (startPrefixLength >= 0 && dp[startPrefixLength] != INF)
                {
                    long phraseCost = terminalCostByNodeAndLength[(state, len)];
                    long candidate = dp[startPrefixLength] + phraseCost;

                    if (candidate < dp[i + 1])
                    {
                        dp[i + 1] = candidate;
                    }
                }
            }
        }

        // Step 5:
        // If dp[n] is still INF, then no valid sequence of phrases can build the full target.
        // Otherwise, dp[n] is the minimum total cost.
        return dp[n] == INF ? -1 : dp[n];
    }
}

// Demo code

var solution = new Solution();

// Example 1
string target1 = "dailyupdate";
string[] phrases1 = { "day", "daily", "up", "update", "lyup" };
int[] costs1 = { 4, 5, 2, 6, 3 };
long result1 = solution.MinimumCost(target1, phrases1, costs1);
Console.WriteLine(result1); // Expected: 11

// Example 2
string target2 = "marketflash";
string[] phrases2 = { "mark", "market", "flash", "ketf", "lash" };
int[] costs2 = { 3, 8, 4, 10, 2 };
long result2 = solution.MinimumCost(target2, phrases2, costs2);
Console.WriteLine(result2); // Expected: 12