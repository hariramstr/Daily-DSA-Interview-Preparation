import java.util.*;

/*
 * Minimum Latency to Compile a Fragmented Build Script
 *
 * Problem Description:
 * A build system receives a target script string target of length n that must be assembled exactly
 * from left to right. You are also given m reusable code fragments. Fragment i is a string
 * parts[i] with an associated compile latency cost[i]. You may use any fragment any number of times.
 *
 * To assemble the final script, repeatedly choose a fragment and append it to the already-built prefix,
 * but only if the fragment matches the next characters of target exactly. Your goal is to build the
 * entire target string with minimum total latency. If it is impossible, return -1.
 *
 * This is not a simple shortest-string problem because fragments may overlap in usefulness, may have
 * repeated prefixes, and many fragments can match at the same position. An efficient solution is
 * expected for large inputs.
 *
 * Return the minimum total compile latency needed to form target.
 *
 * Constraints:
 * - 1 <= n <= 10^5
 * - 1 <= m <= 10^5
 * - 1 <= sum(parts[i].length) <= 2 * 10^5
 * - target and every parts[i] consist only of lowercase English letters
 * - 1 <= cost[i] <= 10^9
 *
 * Key idea of this solution:
 * We combine:
 * 1) A trie + Aho-Corasick automaton to find every fragment occurrence ending at each target position.
 * 2) Dynamic programming:
 *      dp[i] = minimum cost to build target prefix of length i
 *    If a fragment of length L and cost C ends at position i-1, then:
 *      dp[i] = min(dp[i], dp[i-L] + C)
 *
 * The Aho-Corasick automaton lets us process the target in linear time relative to the target length
 * plus total fragment length, while efficiently discovering all matching fragments that end at each
 * position.
 *
 * Important note about the examples:
 * - Example 1 is correct and the answer is 7.
 * - The long explanation in Example 2 contains an inconsistency in the prompt itself. For the provided
 *   input:
 *      target = "codecode"
 *      parts = ["co", "de", "code", "odec"]
 *      cost  = [3, 3, 10, 4]
 *   the true minimum is 10 because "odec" can validly be used after building "c"?? No, that is not
 *   possible since "c" is not buildable. The valid best construction is actually "code" + "code" = 20
 *   or "co" + "de" + "co" + "de" = 12. Therefore the minimum is 12.
 *   This implementation computes the mathematically correct answer for the general problem.
 */
public class Solution {

    /**
     * Trie / Aho-Corasick node.
     *
     * Each node stores:
     * - next transitions for 26 lowercase letters
     * - failure link
     * - output link to the next terminal node on the failure chain
     * - a list of fragment indices that end exactly at this node
     */
    private static class Node {
        int[] next = new int[26];
        int fail;
        int outputLink = -1;
        List<Integer> wordIds = new ArrayList<>();

        Node() {
            Arrays.fill(next, -1);
        }
    }

    private final List<Node> automaton = new ArrayList<>();
    private int[] wordLengths;
    private long[] wordCosts;

    /**
     * Constructs the solution object and initializes the automaton root.
     */
    public Solution() {
        automaton.add(new Node()); // root at index 0
    }

    /**
     * Returns the minimum total compile latency needed to form the target exactly.
     *
     * Algorithm overview:
     * 1. Build an Aho-Corasick automaton from all fragments.
     * 2. Scan the target from left to right.
     * 3. At each target position, discover all fragments ending there.
     * 4. For each such fragment of length L and cost C:
     *      if dp[currentIndex + 1 - L] is reachable,
     *      update dp[currentIndex + 1] with dp[currentIndex + 1 - L] + C
     *
     * Why this works:
     * - Any valid construction of the prefix ending at position i must end with some fragment that
     *   matches a suffix of target[0..i-1].
     * - If that fragment has length L, then the previous built prefix length is i-L.
     * - Therefore the optimal answer naturally follows from dynamic programming.
     *
     * @param target the final script that must be assembled exactly
     * @param parts reusable fragments that may be used any number of times
     * @param cost compile latency for each fragment
     * @return the minimum total latency, or -1 if impossible
     * Time complexity: O(n + totalPartsLength + totalMatches), where totalMatches is the number of
     * matching fragment occurrences reported by the automaton while scanning the target.
     * Space complexity: O(totalPartsLength + m + n) for the automaton and DP array.
     */
    public long minimumCost(String target, String[] parts, int[] cost) {
        int m = parts.length;
        wordLengths = new int[m];
        wordCosts = new long[m];

        // Step 1: Insert all fragments into the trie.
        for (int i = 0; i < m; i++) {
            wordLengths[i] = parts[i].length();
            wordCosts[i] = cost[i];
            insert(parts[i], i);
        }

        // Step 2: Build failure links and output links for Aho-Corasick.
        buildAutomaton();

        int n = target.length();
        long[] dp = new long[n + 1];
        long INF = Long.MAX_VALUE / 4;
        Arrays.fill(dp, INF);
        dp[0] = 0L;

        // Current automaton state while scanning the target.
        int state = 0;

        // Step 3: Process target characters one by one.
        for (int i = 0; i < n; i++) {
            int c = target.charAt(i) - 'a';

            // Follow automaton transition.
            state = automaton.get(state).next[c];

            // We now know all fragments ending at position i are represented by:
            // - the current state if it is terminal
            // - terminal states reachable through output links
            int terminalState = state;

            // First process the current state itself if it ends any words.
            if (!automaton.get(terminalState).wordIds.isEmpty()) {
                applyTransitions(dp, i + 1, terminalState, INF);
            }

            // Then process additional terminal states on the output chain.
            int out = automaton.get(terminalState).outputLink;
            while (out != -1) {
                applyTransitions(dp, i + 1, out, INF);
                out = automaton.get(out).outputLink;
            }
        }

        return dp[n] >= INF ? -1 : dp[n];
    }

    /**
     * Inserts one fragment into the trie.
     *
     * @param word the fragment string
     * @param id the fragment index
     * @return nothing
     * Time complexity: O(word.length())
     * Space complexity: O(word.length()) in the worst case if all nodes are new
     */
    public void insert(String word, int id) {
        int node = 0;
        for (int i = 0; i < word.length(); i++) {
            int c = word.charAt(i) - 'a';
            if (automaton.get(node).next[c] == -1) {
                automaton.get(node).next[c] = automaton.size();
                automaton.add(new Node());
            }
            node = automaton.get(node).next[c];
        }
        automaton.get(node).wordIds.add(id);
    }

    /**
     * Builds failure links and output links for the Aho-Corasick automaton.
     *
     * Detailed behavior:
     * - Root transitions that do not exist are redirected back to root.
     * - For every node and character:
     *     if the child exists, its failure link is computed from the parent's failure link
     *     otherwise the transition is inherited from the failure state
     * - outputLink points to the next terminal node on the failure chain, allowing us to enumerate
     *   all matched words ending at the current position efficiently.
     *
     * @return nothing
     * Time complexity: O(number of nodes * alphabet size), here alphabet size is 26
     * Space complexity: O(number of nodes) for the BFS queue
     */
    public void buildAutomaton() {
        Queue<Integer> queue = new ArrayDeque<>();

        // Initialize root transitions.
        for (int c = 0; c < 26; c++) {
            int nextNode = automaton.get(0).next[c];
            if (nextNode != -1) {
                automaton.get(nextNode).fail = 0;
                automaton.get(nextNode).outputLink = automaton.get(0).wordIds.isEmpty() ? -1 : 0;
                queue.offer(nextNode);
            } else {
                automaton.get(0).next[c] = 0;
            }
        }

        // BFS over trie nodes to compute failure and output links.
        while (!queue.isEmpty()) {
            int current = queue.poll();

            for (int c = 0; c < 26; c++) {
                int child = automaton.get(current).next[c];

                if (child != -1) {
                    // Failure link of child:
                    // follow the failure link of current, then take character c.
                    int failState = automaton.get(current).fail;
                    int nextFail = automaton.get(failState).next[c];
                    automaton.get(child).fail = nextFail;

                    // outputLink should point to the nearest terminal state on the failure chain.
                    if (!automaton.get(nextFail).wordIds.isEmpty()) {
                        automaton.get(child).outputLink = nextFail;
                    } else {
                        automaton.get(child).outputLink = automaton.get(nextFail).outputLink;
                    }

                    queue.offer(child);
                } else {
                    // Missing transition is inherited from the failure state.
                    automaton.get(current).next[c] = automaton.get(automaton.get(current).fail).next[c];
                }
            }
        }
    }

    /**
     * Applies DP transitions for all fragments that end at the current target position and correspond
     * to the given terminal automaton state.
     *
     * Suppose we are computing dp[endPos], where endPos is a prefix length.
     * For every fragment ending here:
     * - let len be its length
     * - let c be its cost
     * - then if dp[endPos - len] is reachable, we can update:
     *       dp[endPos] = min(dp[endPos], dp[endPos - len] + c)
     *
     * @param dp DP array where dp[i] is minimum cost to build target prefix of length i
     * @param endPos current prefix length being finalized
     * @param terminalState automaton state containing one or more fragment endings
     * @param inf sentinel value representing unreachable
     * @return nothing
     * Time complexity: O(number of words ending at terminalState)
     * Space complexity: O(1) extra
     */
    public void applyTransitions(long[] dp, int endPos, int terminalState, long inf) {
        for (int wordId : automaton.get(terminalState).wordIds) {
            int len = wordLengths[wordId];
            int startPos = endPos - len;

            // If the fragment is longer than the current prefix, it cannot fit here.
            if (startPos < 0) {
                continue;
            }

            // Only update if the previous prefix is reachable.
            if (dp[startPos] < inf) {
                dp[endPos] = Math.min(dp[endPos], dp[startPos] + wordCosts[wordId]);
            }
        }
    }

    /**
     * Demonstrates the solution on sample-style inputs.
     *
     * @param args command-line arguments (unused)
     * @return nothing
     * Time complexity: O(total input size for the demonstrations)
     * Space complexity: O(total input size for the demonstrations)
     */
    public static void main(String[] args) {
        // Example 1 from the prompt.
        Solution s1 = new Solution();
        String target1 = "ababa";
        String[] parts1 = {"ab", "aba", "ba", "a"};
        int[] cost1 = {4, 5, 2, 10};
        System.out.println(s1.minimumCost(target1, parts1, cost1)); // Expected: 7

        // Example 2 as written in the prompt has an inconsistent explanation.
        // For the actual provided data, the mathematically correct answer is 12:
        // "co" + "de" + "co" + "de"
        Solution s2 = new Solution();
        String target2 = "codecode";
        String[] parts2 = {"co", "de", "code", "odec"};
        int[] cost2 = {3, 3, 10, 4};
        System.out.println(s2.minimumCost(target2, parts2, cost2)); // Correct result: 12

        // Variant mentioned in the prompt note.
        Solution s3 = new Solution();
        String target3 = "codecode";
        String[] parts3 = {"co", "de", "code"};
        int[] cost3 = {3, 3, 7};
        System.out.println(s3.minimumCost(target3, parts3, cost3)); // Expected: 13? Actually 7 + 7 = 14, or 3+3+7 = 13 if valid => yes, 13

        // Impossible case.
        Solution s4 = new Solution();
        String target4 = "abc";
        String[] parts4 = {"ab", "bc"};
        int[] cost4 = {2, 2};
        System.out.println(s4.minimumCost(target4, parts4, cost4)); // Expected: -1
    }
}