import java.util.*;

/*
Problem Title: Find the Closest Open Gate in a Facility Tree

Problem Description:
A secure facility is modeled as a binary tree. Each room is represented by a node with a unique integer id,
and each node has references to its left and right child rooms. Some rooms contain an emergency gate that is
currently open. You are given the root of the tree, the id of a starting room, and a list of room ids that
contain open gates.

Your task is to return the id of the open gate that can be reached from the starting room using the fewest
number of edges. Movement is allowed both downward to children and upward to a parent, so the shortest route
is not restricted to the starting room's subtree. If multiple open gates are tied for the same minimum distance,
return the one with the smallest room id. If the starting room itself is an open gate, return its id.

You may assume the starting room id exists in the tree, and every gate id in the list also exists in the tree.
The tree can be large, so your solution should be efficient.

Constraints:
- The number of nodes in the tree is in the range [1, 100000].
- Node ids are unique integers in the range [1, 10^9].
- The number of open gates is in the range [1, n].
- The tree is a valid binary tree.

Example 1:
Input: root = [10,5,15,2,7,null,20], start = 7, openGates = [2,20]
Output: 2

Example 2:
Input: root = [8,4,12,1,6,10,14,null,null,5,7], start = 6, openGates = [5,7,10]
Output: 5
*/

public class Solution {

    /**
     * Basic binary tree node definition used by the solution and demo code.
     */
    public static class TreeNode {
        int id;
        TreeNode left;
        TreeNode right;

        TreeNode(int id) {
            this.id = id;
        }
    }

    /**
     * Finds the id of the closest open gate from the given starting room.
     *
     * The key idea is:
     * 1. A binary tree normally allows movement only from parent to child.
     * 2. This problem also allows moving upward to a parent.
     * 3. Therefore, we first convert the tree conceptually into an undirected graph by recording:
     *    - each node by id
     *    - each node's parent
     * 4. Then we run a breadth-first search (BFS) starting from the start room id.
     * 5. BFS explores nodes in increasing order of distance, so the first distance level that contains
     *    any open gate is guaranteed to be the minimum distance.
     * 6. If multiple open gates appear at that same minimum distance, we return the smallest id.
     *
     * @param root the root of the facility tree
     * @param start the id of the starting room; guaranteed to exist in the tree
     * @param openGates list of room ids that contain open gates; each id is guaranteed to exist in the tree
     * @return the id of the closest open gate; if multiple are tied by distance, returns the smallest id
     * Time complexity: O(n + g), where n is the number of nodes and g is the number of open gates.
     * BFS and tree traversal are both linear.
     * Space complexity: O(n + g), for parent mapping, node lookup, visited set, queue, and gate set.
     */
    public int findClosestOpenGate(TreeNode root, int start, List<Integer> openGates) {
        // Convert the list of open gate ids into a HashSet so that:
        // - checking whether a room is an open gate becomes O(1) average time
        // - this is much faster than scanning the list repeatedly during BFS
        Set<Integer> gateSet = new HashSet<>(openGates);

        // If the starting room itself is an open gate, the answer is immediately the start id.
        // This satisfies the problem requirement directly and avoids unnecessary work.
        if (gateSet.contains(start)) {
            return start;
        }

        // We need two mappings:
        //
        // 1) parentMap:
        //    child room id -> parent TreeNode
        //    This lets us move upward during BFS.
        //
        // 2) nodeMap:
        //    room id -> TreeNode
        //    This lets us quickly locate the actual node object for any id.
        Map<Integer, TreeNode> parentMap = new HashMap<>();
        Map<Integer, TreeNode> nodeMap = new HashMap<>();

        // Build both maps with one tree traversal.
        buildMaps(root, null, parentMap, nodeMap);

        // Get the actual starting node from its id.
        TreeNode startNode = nodeMap.get(start);

        // Standard BFS setup:
        // - queue stores nodes to process level by level
        // - visited prevents revisiting nodes and getting stuck in cycles
        //   (once we allow parent movement, the tree behaves like an undirected graph)
        Queue<TreeNode> queue = new ArrayDeque<>();
        Set<Integer> visited = new HashSet<>();

        queue.offer(startNode);
        visited.add(startNode.id);

        // BFS proceeds level by level.
        // Each level corresponds to all rooms at the same distance from the start.
        while (!queue.isEmpty()) {
            int levelSize = queue.size();

            // We will inspect every node at the current distance.
            // If any of them are open gates, we must choose the smallest id among them,
            // because all nodes in this level are tied by shortest distance.
            int bestGateAtThisDistance = Integer.MAX_VALUE;
            boolean foundGateAtThisDistance = false;

            // Process exactly one BFS level.
            for (int i = 0; i < levelSize; i++) {
                TreeNode current = queue.poll();

                // Check whether the current room is an open gate.
                // If yes, record it as a candidate for this distance level.
                if (gateSet.contains(current.id)) {
                    foundGateAtThisDistance = true;
                    bestGateAtThisDistance = Math.min(bestGateAtThisDistance, current.id);
                }

                // Explore the left child if it exists and has not been visited.
                if (current.left != null && visited.add(current.left.id)) {
                    queue.offer(current.left);
                }

                // Explore the right child if it exists and has not been visited.
                if (current.right != null && visited.add(current.right.id)) {
                    queue.offer(current.right);
                }

                // Explore the parent if it exists and has not been visited.
                TreeNode parent = parentMap.get(current.id);
                if (parent != null && visited.add(parent.id)) {
                    queue.offer(parent);
                }
            }

            // If we found one or more open gates at this BFS level,
            // this is the minimum possible distance.
            // Return the smallest id among those gates.
            if (foundGateAtThisDistance) {
                return bestGateAtThisDistance;
            }
        }

        // According to the problem, there is at least one open gate and all ids exist in the tree.
        // So execution should never logically reach here.
        // Returning -1 is a defensive fallback.
        return -1;
    }

    /**
     * Traverses the tree once to build:
     * 1. a mapping from node id to parent node
     * 2. a mapping from node id to the node object itself
     *
     * This preprocessing is what allows the later BFS to move both downward and upward efficiently.
     *
     * @param node the current node being visited
     * @param parent the parent of the current node, or null if the current node is the root
     * @param parentMap map storing child id -> parent node
     * @param nodeMap map storing node id -> node object
     * @return nothing; the maps are filled by side effect
     * Time complexity: O(n), where n is the number of nodes in the tree.
     * Space complexity: O(n), due to recursion stack in worst case and stored mappings.
     */
    public void buildMaps(TreeNode node,
                          TreeNode parent,
                          Map<Integer, TreeNode> parentMap,
                          Map<Integer, TreeNode> nodeMap) {
        // Base case: if the current node is null, there is nothing to process.
        if (node == null) {
            return;
        }

        // Record the current node in the id -> node lookup map.
        nodeMap.put(node.id, node);

        // Record the parent relationship for upward traversal later.
        // For the root, parent is null, which is perfectly fine.
        parentMap.put(node.id, parent);

        // Recursively process the left subtree, passing the current node as parent.
        buildMaps(node.left, node, parentMap, nodeMap);

        // Recursively process the right subtree, passing the current node as parent.
        buildMaps(node.right, node, parentMap, nodeMap);
    }

    /**
     * Convenience overload that accepts the open gates as an int array.
     *
     * @param root the root of the facility tree
     * @param start the id of the starting room
     * @param openGates array of room ids that contain open gates
     * @return the id of the closest open gate
     * Time complexity: O(n + g), where n is the number of nodes and g is the number of open gates.
     * Space complexity: O(n + g).
     */
    public int findClosestOpenGate(TreeNode root, int start, int[] openGates) {
        List<Integer> gates = new ArrayList<>(openGates.length);
        for (int gate : openGates) {
            gates.add(gate);
        }
        return findClosestOpenGate(root, start, gates);
    }

    /**
     * Builds a binary tree from a level-order array representation where null means "no node".
     *
     * Example:
     * [10, 5, 15, 2, 7, null, 20]
     *
     * This helper is used only for demonstration in main.
     *
     * @param values level-order node values, where null indicates a missing node
     * @return the root of the constructed binary tree, or null if the input is empty or starts with null
     * Time complexity: O(n), where n is the number of array entries.
     * Space complexity: O(n), for the queue and created nodes.
     */
    public static TreeNode buildTreeFromLevelOrder(Integer[] values) {
        if (values == null || values.length == 0 || values[0] == null) {
            return null;
        }

        TreeNode root = new TreeNode(values[0]);
        Queue<TreeNode> queue = new ArrayDeque<>();
        queue.offer(root);

        int index = 1;

        while (!queue.isEmpty() && index < values.length) {
            TreeNode current = queue.poll();

            if (index < values.length && values[index] != null) {
                current.left = new TreeNode(values[index]);
                queue.offer(current.left);
            }
            index++;

            if (index < values.length && values[index] != null) {
                current.right = new TreeNode(values[index]);
                queue.offer(current.right);
            }
            index++;
        }

        return root;
    }

    /**
     * Demonstrates the solution using the sample inputs from the problem statement.
     *
     * @param args command-line arguments; not used
     * @return nothing
     * Time complexity: O(n) for each demonstration due to tree construction and solving.
     * Space complexity: O(n) for each demonstration.
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1:
        // Tree: [10,5,15,2,7,null,20]
        // Start: 7
        // Open gates: [2,20]
        // Distances:
        // - to 2: 7 -> 5 -> 2 = 2 edges
        // - to 20: 7 -> 5 -> 10 -> 15 -> 20 = 4 edges
        // Expected answer: 2
        Integer[] values1 = {10, 5, 15, 2, 7, null, 20};
        TreeNode root1 = buildTreeFromLevelOrder(values1);
        int result1 = solution.findClosestOpenGate(root1, 7, new int[]{2, 20});
        System.out.println(result1); // Expected: 2

        // Example 2:
        // Tree: [8,4,12,1,6,10,14,null,null,5,7]
        // Start: 6
        // Open gates: [5,7,10]
        // Distances:
        // - to 5: 6 -> 5 = 1 edge
        // - to 7: 6 -> 7 = 1 edge
        // - to 10: 6 -> 4 -> 8 -> 12 -> 10 = 4 edges
        // Tie between 5 and 7 at distance 1, choose smaller id => 5
        // Expected answer: 5
        Integer[] values2 = {8, 4, 12, 1, 6, 10, 14, null, null, 5, 7};
        TreeNode root2 = buildTreeFromLevelOrder(values2);
        int result2 = solution.findClosestOpenGate(root2, 6, new int[]{5, 7, 10});
        System.out.println(result2); // Expected: 5

        // Additional quick demonstration:
        // If the start node itself is an open gate, return it immediately.
        Integer[] values3 = {1, 2, 3};
        TreeNode root3 = buildTreeFromLevelOrder(values3);
        int result3 = solution.findClosestOpenGate(root3, 2, new int[]{2, 3});
        System.out.println(result3); // Expected: 2
    }
}