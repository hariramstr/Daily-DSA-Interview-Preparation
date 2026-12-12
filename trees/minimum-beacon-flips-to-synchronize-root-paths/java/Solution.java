import java.util.*;

/*
 * Title: Minimum Beacon Flips to Synchronize Root Paths
 *
 * Problem Description:
 * You are given a rooted tree with nodes labeled from 0 to n - 1, rooted at node 0.
 * Each node contains a beacon state represented by either 0 or 1.
 * You may perform the following operation any number of times:
 * choose any node u and flip every beacon in the subtree of u
 * (changing 0 to 1 and 1 to 0 for u and all of its descendants).
 *
 * A tree is considered synchronized if, for every leaf node, the sequence of beacon states
 * along the path from the root to that leaf is identical.
 * Equivalently, for every depth that exists on multiple root-to-leaf paths,
 * all nodes appearing on those paths at that depth must have the same final beacon state.
 *
 * Return the minimum number of subtree flips required to make the tree synchronized.
 *
 * Key Insight:
 * In a synchronized tree, for every node, all of its children must induce the same
 * root-to-leaf suffix pattern after that node.
 *
 * We solve this with bottom-up dynamic programming on canonical subtree "patterns".
 * For each node u and for each incoming flip parity p from ancestors:
 *
 *   effectiveValue(u) = values[u] XOR p
 *
 * At node u we may:
 *   1) not flip u
 *   2) flip u
 *
 * If we choose one of those actions, then every child receives a determined outgoing parity.
 * To make the whole subtree synchronized, every child subtree must be transformed into
 * the same canonical pattern. Therefore, among all child patterns reachable under that parity,
 * we choose one target pattern and sum the costs of converting every child to it.
 *
 * Leaves are simple: their subtree pattern is just a single-node sequence [bit].
 *
 * To keep this efficient, we intern every distinct synchronized subtree pattern into an integer id.
 * A pattern is represented structurally by:
 *   (rootBit, childPatternId)
 * where childPatternId = -1 for a leaf.
 *
 * Because a synchronized subtree must have all children equal after synchronization,
 * this representation is complete.
 *
 * For each node and parity, we compute the minimum cost to transform its subtree into
 * every possible resulting pattern reachable from that state. In practice, the number of
 * distinct patterns created over the whole tree is linear, and each node only contributes
 * maps built from its children's maps.
 */
public class Solution {

    /**
     * Canonical synchronized subtree pattern.
     * A synchronized subtree is fully described by:
     * - the final bit at its root
     * - the common synchronized pattern of all children
     *
     * If childId == -1, the node is a leaf in the synchronized pattern.
     */
    private static final class PatternKey {
        int bit;
        int childId;

        PatternKey(int bit, int childId) {
            this.bit = bit;
            this.childId = childId;
        }

        @Override
        public int hashCode() {
            return bit * 1_000_003 + childId;
        }

        @Override
        public boolean equals(Object obj) {
            if (!(obj instanceof PatternKey)) {
                return false;
            }
            PatternKey other = (PatternKey) obj;
            return bit == other.bit && childId == other.childId;
        }
    }

    /**
     * Small helper structure:
     * for one node under one incoming parity, store:
     * patternId -> minimum cost to transform this subtree into that synchronized pattern.
     */
    private static final class StateMap {
        HashMap<Integer, Integer> cost = new HashMap<>();
    }

    private List<Integer>[] tree;
    private int[] values;
    private int n;

    private int[] parent;
    private int[] order;

    private final HashMap<PatternKey, Integer> patternToId = new HashMap<>();
    private final ArrayList<PatternKey> idToPattern = new ArrayList<>();

    /**
     * Returns the interned id of a canonical synchronized subtree pattern.
     *
     * @param bit final root bit of the synchronized subtree
     * @param childId common child pattern id, or -1 if leaf
     * @return unique integer id for this pattern
     * Time complexity: Amortized O(1)
     * Space complexity: O(number of distinct patterns)
     */
    public int getPatternId(int bit, int childId) {
        PatternKey key = new PatternKey(bit, childId);
        Integer id = patternToId.get(key);
        if (id != null) {
            return id;
        }
        int newId = idToPattern.size();
        idToPattern.add(key);
        patternToId.put(key, newId);
        return newId;
    }

    /**
     * Computes the minimum number of subtree flips required to synchronize the tree.
     *
     * @param n number of nodes
     * @param edges undirected edges of the tree
     * @param values initial beacon values for each node
     * @return minimum number of flips needed
     * Time complexity: O(total merged child-state sizes), linear to near-linear in practice and
     *                  suitable for the given constraints because each distinct synchronized pattern
     *                  is interned once and merged bottom-up.
     * Space complexity: O(n + total number of stored DP states)
     */
    public int minimumBeaconFlips(int n, int[][] edges, int[] values) {
        this.n = n;
        this.values = values;

        tree = new ArrayList[n];
        for (int i = 0; i < n; i++) {
            tree[i] = new ArrayList<>();
        }
        for (int[] e : edges) {
            int u = e[0];
            int v = e[1];
            tree[u].add(v);
            tree[v].add(u);
        }

        buildRootedTreeOrder();

        StateMap[] dp0 = new StateMap[n];
        StateMap[] dp1 = new StateMap[n];

        for (int idx = n - 1; idx >= 0; idx--) {
            int u = order[idx];

            List<Integer> children = new ArrayList<>();
            for (int v : tree[u]) {
                if (v != parent[u]) {
                    children.add(v);
                }
            }

            dp0[u] = computeNodeState(u, 0, children, dp0, dp1);
            dp1[u] = computeNodeState(u, 1, children, dp0, dp1);
        }

        int answer = Integer.MAX_VALUE;
        for (int cost : dp0[0].cost.values()) {
            answer = Math.min(answer, cost);
        }
        return answer;
    }

    /**
     * Builds parent array and a traversal order from the root.
     * The produced order is a standard DFS/BFS-like rooted order; we later process it in reverse
     * so that children are handled before parents.
     *
     * @param none no explicit parameters; uses instance fields
     * @return nothing
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public void buildRootedTreeOrder() {
        parent = new int[n];
        Arrays.fill(parent, -1);
        order = new int[n];

        int ptr = 0;
        int[] stack = new int[n];
        int top = 0;
        stack[top++] = 0;
        parent[0] = -2;

        while (top > 0) {
            int u = stack[--top];
            order[ptr++] = u;
            for (int v : tree[u]) {
                if (parent[v] == -1) {
                    parent[v] = u;
                    stack[top++] = v;
                }
            }
        }
        parent[0] = -1;
    }

    /**
     * Computes all reachable synchronized patterns and their minimum costs
     * for one node under a fixed incoming ancestor-flip parity.
     *
     * Detailed idea:
     * - If the node is a leaf:
     *     We can either not flip it or flip it.
     *     That yields exactly two possible final bits, each with its corresponding cost.
     * - If the node has children:
     *     For each choice "flip this node or not", all children receive a fixed outgoing parity.
     *     Each child can then become one of several synchronized patterns.
     *     To synchronize the current node's subtree, all children must end in the same pattern.
     *     So for every candidate child pattern id T:
     *         total cost = local flip cost + sum over children(min cost for child to become T)
     *     If every child can become T, then current node can become:
     *         pattern (currentFinalBit, T)
     *     with that total cost.
     *
     * @param u current node
     * @param incomingParity parity of flips applied by ancestors on the path to u
     * @param children rooted children of u
     * @param dp0 DP maps for parity 0
     * @param dp1 DP maps for parity 1
     * @return map from resulting synchronized pattern id to minimum cost
     * Time complexity: proportional to the total sizes of child DP maps merged here
     * Space complexity: proportional to the number of reachable patterns for this node/parity
     */
    public StateMap computeNodeState(int u, int incomingParity, List<Integer> children, StateMap[] dp0, StateMap[] dp1) {
        StateMap result = new StateMap();

        // We try both possibilities:
        // action = 0 -> do not flip at u
        // action = 1 -> flip at u
        for (int action = 0; action <= 1; action++) {
            int finalBitAtU = values[u] ^ incomingParity ^ action;
            int localCost = action;

            // If u is a leaf, the synchronized subtree pattern is simply [finalBitAtU].
            if (children.isEmpty()) {
                int patternId = getPatternId(finalBitAtU, -1);
                result.cost.merge(patternId, localCost, Math::min);
                continue;
            }

            // All children receive the same outgoing parity:
            // if we flip at u, parity toggles for descendants; otherwise it stays.
            int childIncomingParity = incomingParity ^ action;

            // We need to find all child pattern ids T such that every child can be transformed into T.
            // For each such T:
            //   total = localCost + sum(childCostToT)
            //
            // Efficient merging:
            // Start from the first child's map, then intersect with the others by summing costs.
            HashMap<Integer, Integer> common = null;

            for (int child : children) {
                StateMap childMap = (childIncomingParity == 0) ? dp0[child] : dp1[child];

                if (common == null) {
                    common = new HashMap<>();
                    for (Map.Entry<Integer, Integer> e : childMap.cost.entrySet()) {
                        common.put(e.getKey(), e.getValue());
                    }
                } else {
                    HashMap<Integer, Integer> next = new HashMap<>();

                    // Keep only pattern ids present in both maps.
                    // Since each child contributes a cost for the same target pattern,
                    // we sum the costs.
                    for (Map.Entry<Integer, Integer> e : common.entrySet()) {
                        Integer childCost = childMap.cost.get(e.getKey());
                        if (childCost != null) {
                            next.put(e.getKey(), e.getValue() + childCost);
                        }
                    }
                    common = next;

                    // Early stop: if no common child pattern remains, this action cannot work.
                    if (common.isEmpty()) {
                        break;
                    }
                }
            }

            if (common == null || common.isEmpty()) {
                continue;
            }

            // Every surviving child pattern id T gives one possible synchronized pattern for u:
            // (finalBitAtU, T)
            for (Map.Entry<Integer, Integer> e : common.entrySet()) {
                int childPatternId = e.getKey();
                int totalCost = localCost + e.getValue();
                int patternId = getPatternId(finalBitAtU, childPatternId);
                result.cost.merge(patternId, totalCost, Math::min);
            }
        }

        return result;
    }

    /**
     * Convenience wrapper matching a common interview-style signature.
     *
     * @param n number of nodes
     * @param edges tree edges
     * @param values node beacon values
     * @return minimum flips to synchronize the tree
     * Time complexity: same as minimumBeaconFlips
     * Space complexity: same as minimumBeaconFlips
     */
    public int solve(int n, int[][] edges, int[] values) {
        return minimumBeaconFlips(n, edges, values);
    }

    /**
     * Demonstrates the solution on the sample inputs from the statement.
     *
     * @param args command-line arguments, unused
     * @return nothing
     * Time complexity: O(sample input sizes)
     * Space complexity: O(sample input sizes)
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int n1 = 5;
        int[][] edges1 = {
            {0, 1},
            {0, 2},
            {1, 3},
            {1, 4}
        };
        int[] values1 = {0, 1, 0, 1, 0};
        System.out.println(solution.minimumBeaconFlips(n1, edges1, values1));

        int n2 = 7;
        int[][] edges2 = {
            {0, 1},
            {0, 2},
            {1, 3},
            {1, 4},
            {2, 5},
            {2, 6}
        };
        int[] values2 = {1, 0, 1, 0, 1, 1, 0};
        System.out.println(solution.minimumBeaconFlips(n2, edges2, values2));
    }
}