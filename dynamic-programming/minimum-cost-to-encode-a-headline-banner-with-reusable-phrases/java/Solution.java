import java.util.*;

/*
Problem Title: Minimum Cost to Encode a Headline Banner with Reusable Phrases

Problem Description:
A news platform needs to generate a long banner text target for a live homepage.
To reduce transmission cost, the banner is assembled from a library of reusable phrases.
Each phrase can be used any number of times, and using phrase phrases[i] adds costs[i]
to the total cost. You may place a phrase only if it exactly matches the next characters
of target at the current position.

Your task is to compute the minimum total cost required to form the entire target,
or return -1 if it is impossible.

Unlike a simple word break problem, the phrase library may contain overlapping phrases,
duplicate strings with different costs, and very large total input size. A correct
solution must efficiently handle many phrase matches against the target and choose
the globally optimal combination.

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

/**
 * A complete runnable solution for computing the minimum cost to build a target string
 * using reusable phrases with associated costs.
 *
 * The core idea is:
 * 1. Build an Aho-Corasick automaton from all phrases.
 * 2. Scan the target once to discover every phrase occurrence ending at each position.
 * 3. Run dynamic programming:
 *      dp[i] = minimum cost to build target prefix of length i
 *    If a phrase of length L ends at position i-1, then:
 *      dp[i] = min(dp[i], dp[i - L] + phraseCost)
 *
 * This is efficient because:
 * - Total phrase length is at most 2 * 10^5
 * - The target length is at most 10^5
 * - Aho-Corasick lets us match all phrases against the target in near-linear time
 */
public class Solution {

    /**
     * A large value used as "infinity" for DP.
     * We use long because costs can accumulate up to very large values.
     */
    private static final long INF = Long.MAX_VALUE / 4;

    /**
     * Trie / automaton node for Aho-Corasick.
     *
     * Each node represents a prefix of some inserted phrase.
     * - next[c] stores the transition for character c
     * - fail is the failure link
     * - outputs stores all phrase endings that end at this node
     */
    private static class Node {
        int[] next = new int[26];
        int fail;
        List<PatternInfo> outputs = new ArrayList<>();

        Node() {
            Arrays.fill(next, -1);
            fail = 0;
        }
    }

    /**
     * Stores one phrase ending:
     * - length: phrase length
     * - cost:   phrase cost
     *
     * We keep these because when a phrase ends at target position i,
     * we can transition in DP from i + 1 - length to i + 1 with added cost.
     */
    private static class PatternInfo {
        int length;
        long cost;

        PatternInfo(int length, long cost) {
            this.length = length;
            this.cost = cost;
        }
    }

    /**
     * Computes the minimum total cost to build the full target string using reusable phrases.
     *
     * Detailed algorithm:
     * 1. If duplicate phrases exist with different costs, keep only the minimum cost for each unique phrase.
     *    This is always safe because using a more expensive duplicate is never beneficial.
     * 2. Build an Aho-Corasick automaton from the unique phrases.
     * 3. Scan the target from left to right through the automaton.
     *    Every time we reach a node, all outputs at that node correspond to phrases ending here.
     * 4. Use dynamic programming:
     *      dp[i] = minimum cost to build target[0..i-1]
     *    Initialize dp[0] = 0.
     *    For every phrase of length L and cost C ending at position i-1:
     *      dp[i] = min(dp[i], dp[i-L] + C), if dp[i-L] is reachable.
     * 5. Return dp[n] if reachable, otherwise -1.
     *
     * @param target  the banner text that must be formed exactly
     * @param phrases the reusable phrase library
     * @param costs   the cost of using each corresponding phrase
     * @return the minimum total cost to build the entire target, or -1 if impossible
     *
     * Time complexity:
     * O(S + N + M), where:
     * - S = total length of all phrases
     * - N = target length
     * - M = total number of phrase matches reported while scanning target
     * In standard Aho-Corasick terms, this is near-linear in input size plus output size.
     *
     * Space complexity:
     * O(S + U + N), where:
     * - S = automaton size proportional to total phrase length
     * - U = number of unique phrases / outputs
     * - N = DP array size
     */
    public long minimumCost(String target, String[] phrases, int[] costs) {
        // Step 1:
        // Deduplicate phrases by keeping the minimum cost for each exact string.
        //
        // Why this is correct:
        // If the same phrase appears multiple times with different costs, we would never
        // choose a more expensive version because both produce exactly the same substring.
        Map<String, Long> minCostByPhrase = new HashMap<>();
        for (int i = 0; i < phrases.length; i++) {
            String phrase = phrases[i];
            long cost = costs[i];
            minCostByPhrase.merge(phrase, cost, Math::min);
        }

        // Step 2:
        // Build the Aho-Corasick automaton from the unique phrases.
        List<Node> trie = new ArrayList<>();
        trie.add(new Node()); // root at index 0

        for (Map.Entry<String, Long> entry : minCostByPhrase.entrySet()) {
            insertPhrase(trie, entry.getKey(), entry.getValue());
        }

        buildFailureLinks(trie);

        // Step 3:
        // Dynamic programming over target prefixes.
        //
        // dp[i] means:
        // minimum cost to build the first i characters of target.
        //
        // So:
        // dp[0] = 0 because empty prefix costs nothing.
        // dp[n] is the answer for the full target.
        int n = target.length();
        long[] dp = new long[n + 1];
        Arrays.fill(dp, INF);
        dp[0] = 0;

        // Step 4:
        // Scan the target through the automaton.
        //
        // state = current automaton node after reading target[0..i]
        int state = 0;

        for (int i = 0; i < n; i++) {
            int ch = target.charAt(i) - 'a';

            // Move through the automaton using the precomputed transitions.
            state = trie.get(state).next[ch];

            // Every output at this state corresponds to a phrase that ends at position i.
            //
            // If a phrase has length L, then it covers target[i-L+1 .. i].
            // Therefore, it can extend a valid construction of prefix length (i+1-L)
            // into a valid construction of prefix length (i+1).
            for (PatternInfo pattern : trie.get(state).outputs) {
                int len = pattern.length;
                int endPrefixLength = i + 1;
                int startPrefixLength = endPrefixLength - len;

                // Only valid if the phrase fits and the earlier prefix is reachable.
                if (startPrefixLength >= 0 && dp[startPrefixLength] != INF) {
                    dp[endPrefixLength] = Math.min(dp[endPrefixLength], dp[startPrefixLength] + pattern.cost);
                }
            }
        }

        return dp[n] == INF ? -1 : dp[n];
    }

    /**
     * Inserts one phrase into the trie and records its ending information.
     *
     * @param trie   the automaton node list
     * @param phrase the phrase to insert
     * @param cost   the minimum cost associated with this phrase
     * @return nothing
     *
     * Time complexity:
     * O(phrase.length())
     *
     * Space complexity:
     * O(phrase.length()) in the worst case if all nodes are newly created
     */
    public void insertPhrase(List<Node> trie, String phrase, long cost) {
        int node = 0;

        // Walk character by character, creating trie nodes as needed.
        for (int i = 0; i < phrase.length(); i++) {
            int ch = phrase.charAt(i) - 'a';
            if (trie.get(node).next[ch] == -1) {
                trie.get(node).next[ch] = trie.size();
                trie.add(new Node());
            }
            node = trie.get(node).next[ch];
        }

        // Mark that a phrase ends at this node.
        trie.get(node).outputs.add(new PatternInfo(phrase.length(), cost));
    }

    /**
     * Builds failure links for the Aho-Corasick automaton and also completes all transitions,
     * so every next[state][char] becomes a valid automaton move.
     *
     * Important detail:
     * We also merge output lists from failure links into child nodes.
     * That way, when we arrive at a node while scanning the target, its outputs already include:
     * - phrases ending exactly at this node
     * - phrases ending at suffix states reachable through failure links
     *
     * This makes the scan logic very simple.
     *
     * @param trie the automaton node list
     * @return nothing
     *
     * Time complexity:
     * O(number of nodes * alphabet size + total merged outputs in practice)
     * Since alphabet size is fixed at 26, this is effectively linear in trie size.
     *
     * Space complexity:
     * O(number of nodes) for the BFS queue, excluding the trie itself
     */
    public void buildFailureLinks(List<Node> trie) {
        Queue<Integer> queue = new ArrayDeque<>();

        // Initialize root transitions.
        //
        // For any missing edge from root, point it back to root itself.
        // This lets us do state = next[state][ch] without extra while-loops later.
        for (int c = 0; c < 26; c++) {
            int nextNode = trie.get(0).next[c];
            if (nextNode == -1) {
                trie.get(0).next[c] = 0;
            } else {
                trie.get(nextNode).fail = 0;
                queue.offer(nextNode);
            }
        }

        // Standard BFS over trie levels.
        while (!queue.isEmpty()) {
            int current = queue.poll();

            for (int c = 0; c < 26; c++) {
                int child = trie.get(current).next[c];

                if (child == -1) {
                    // If this transition does not exist, inherit the transition from the fail state.
                    trie.get(current).next[c] = trie.get(trie.get(current).fail).next[c];
                } else {
                    // Compute failure link for the child.
                    int failState = trie.get(trie.get(current).fail).next[c];
                    trie.get(child).fail = failState;

                    // Merge outputs from the failure state into the child.
                    //
                    // Why?
                    // Suppose a longer matched prefix also has a suffix that is itself a phrase.
                    // Then when we arrive at this child, both phrases end here and should be considered.
                    trie.get(child).outputs.addAll(trie.get(failState).outputs);

                    queue.offer(child);
                }
            }
        }
    }

    /**
     * Convenience wrapper that returns an int when possible, or -1 if impossible.
     * This method is useful if a platform expects an integer-style answer.
     *
     * Note:
     * The true computation uses long internally because costs can be large.
     *
     * @param target  the banner text that must be formed exactly
     * @param phrases the reusable phrase library
     * @param costs   the cost of using each corresponding phrase
     * @return the minimum total cost as an int if reachable, otherwise -1
     *
     * Time complexity:
     * Same as minimumCost(...)
     *
     * Space complexity:
     * Same as minimumCost(...)
     */
    public int minimumCostAsInt(String target, String[] phrases, int[] costs) {
        long answer = minimumCost(target, phrases, costs);
        if (answer == -1) {
            return -1;
        }
        if (answer > Integer.MAX_VALUE) {
            throw new ArithmeticException("Answer exceeds int range: " + answer);
        }
        return (int) answer;
    }

    /**
     * Demonstrates the solution on the sample inputs from the problem statement.
     *
     * Expected outputs:
     * Example 1 -> 11
     * Example 2 -> 12
     *
     * @param args command-line arguments (not used)
     * @return nothing
     *
     * Time complexity:
     * O(total demo input size + matches)
     *
     * Space complexity:
     * O(total demo input size)
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        String target1 = "dailyupdate";
        String[] phrases1 = {"day", "daily", "up", "update", "lyup"};
        int[] costs1 = {4, 5, 2, 6, 3};
        long result1 = solution.minimumCost(target1, phrases1, costs1);
        System.out.println(result1); // Expected: 11

        String target2 = "marketflash";
        String[] phrases2 = {"mark", "market", "flash", "ketf", "lash"};
        int[] costs2 = {3, 8, 4, 10, 2};
        long result2 = solution.minimumCost(target2, phrases2, costs2);
        System.out.println(result2); // Expected: 12
    }
}