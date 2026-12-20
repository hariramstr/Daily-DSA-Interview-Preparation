import java.util.*;

/*
Problem Title: Find the Smallest Root Subtree Covering Flagged Devices

Problem Description:
You are given the root of a binary tree representing a network of devices. Each node has a unique integer id, and some devices are marked as flagged because they require an urgent firmware update. Your task is to return the id of the highest device that is still the smallest subtree root containing all flagged devices.

In other words, among all nodes whose subtree contains every flagged node in the tree, find the deepest such node. That node is the root of the smallest connected subtree that covers all flagged devices. If exactly one device is flagged, return that device's id. If no devices are flagged, return -1.

A subtree of a node consists of the node itself and all of its descendants. The tree is not necessarily balanced.

You must design an algorithm that works efficiently for large trees.

Constraints:
- The number of nodes in the tree is in the range [1, 10^5].
- Node ids are unique integers in the range [1, 10^9].
- Each node has at most two children.
- The number of flagged devices is between 0 and n.
- The input guarantees that every flagged id appears in the tree.

Example 1:
Input:
root = [10,5,15,2,7,null,20]
flagged = [2,7]
Output:
5

Example 2:
Input:
root = [8,3,12,1,6,10,14,null,null,4,7]
flagged = [4,7,10]
Output:
8
*/

public class Solution {

    /**
     * Basic binary tree node used for the device network.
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
     * Helper object returned by the DFS.
     * It stores:
     * 1) how many flagged nodes were found in the current subtree
     * 2) the answer node if this subtree already determined the smallest covering root
     */
    private static class Result {
        int flaggedCountInSubtree;
        TreeNode answerNode;

        Result(int flaggedCountInSubtree, TreeNode answerNode) {
            this.flaggedCountInSubtree = flaggedCountInSubtree;
            this.answerNode = answerNode;
        }
    }

    /**
     * Finds the id of the deepest node whose subtree contains all flagged devices.
     * If there are no flagged devices, returns -1.
     *
     * The key idea:
     * - Count how many flagged nodes exist in each subtree.
     * - The first node encountered in postorder traversal whose subtree count equals
     *   the total number of flagged nodes is the deepest subtree containing them all.
     *
     * Why postorder works:
     * - We solve left subtree first, then right subtree, then current node.
     * - Therefore, if a deeper node already contains all flagged nodes, we keep that answer.
     * - Only if neither child already contains all flagged nodes do we consider the current node.
     *
     * @param root the root of the binary tree
     * @param flaggedIds the collection of flagged device ids
     * @return the id of the smallest subtree root containing all flagged devices, or -1 if none are flagged
     * Time complexity: O(n + k), where n is the number of tree nodes and k is the number of flagged ids
     * Space complexity: O(k + h), where h is the tree height due to recursion stack
     */
    public int findSmallestCoveringSubtreeRoot(TreeNode root, Collection<Integer> flaggedIds) {
        if (flaggedIds == null || flaggedIds.isEmpty()) {
            return -1;
        }

        Set<Integer> flaggedSet = new HashSet<>(flaggedIds);
        int totalFlagged = flaggedSet.size();

        Result result = dfs(root, flaggedSet, totalFlagged);

        return result.answerNode == null ? -1 : result.answerNode.id;
    }

    /**
     * Performs a postorder DFS and returns:
     * - how many flagged nodes are inside the current subtree
     * - the deepest node already known to contain all flagged nodes
     *
     * Detailed logic:
     * 1) Recurse into the left subtree.
     * 2) Recurse into the right subtree.
     * 3) Count whether the current node itself is flagged.
     * 4) Add left count + right count + self contribution.
     * 5) If the left subtree already found the answer, return it immediately.
     *    This is correct because left answer is deeper than current.
     * 6) Else if the right subtree already found the answer, return it.
     *    This is also deeper than current.
     * 7) Else if the current subtree count equals total flagged count,
     *    then current node is the smallest subtree root containing all flagged nodes.
     * 8) Otherwise, no answer exists yet in this subtree.
     *
     * @param node current tree node being processed
     * @param flaggedSet set of flagged ids for O(1) membership checks
     * @param totalFlagged total number of flagged nodes in the whole tree
     * @return a Result object containing subtree flagged count and discovered answer node
     * Time complexity: O(n), because each node is visited once
     * Space complexity: O(h), where h is the recursion depth
     */
    private Result dfs(TreeNode node, Set<Integer> flaggedSet, int totalFlagged) {
        if (node == null) {
            return new Result(0, null);
        }

        // Step 1: Process the entire left subtree first.
        // This ensures that if the answer is somewhere deep on the left side,
        // we discover it before considering the current node.
        Result leftResult = dfs(node.left, flaggedSet, totalFlagged);

        // Step 2: Process the entire right subtree next.
        // Same reasoning: if the answer is deep on the right side,
        // we want to discover it before considering the current node.
        Result rightResult = dfs(node.right, flaggedSet, totalFlagged);

        // Step 3: Determine whether the current node itself is flagged.
        // If yes, it contributes 1 to the flagged count of this subtree.
        int selfFlagged = flaggedSet.contains(node.id) ? 1 : 0;

        // Step 4: Compute the total number of flagged nodes inside the current subtree.
        // This is simply:
        // flagged in left subtree + flagged in right subtree + current node if flagged
        int currentSubtreeFlaggedCount =
                leftResult.flaggedCountInSubtree
                        + rightResult.flaggedCountInSubtree
                        + selfFlagged;

        // Step 5: If the left subtree already found a valid answer node,
        // return it immediately.
        //
        // Why is this safe?
        // Because that answer node is deeper than the current node.
        // Since we want the deepest node whose subtree contains all flagged nodes,
        // a child answer always beats the current node.
        if (leftResult.answerNode != null) {
            return new Result(currentSubtreeFlaggedCount, leftResult.answerNode);
        }

        // Step 6: If the right subtree already found a valid answer node,
        // return it immediately for the same reason.
        if (rightResult.answerNode != null) {
            return new Result(currentSubtreeFlaggedCount, rightResult.answerNode);
        }

        // Step 7: If neither child already solved the problem, check the current node.
        //
        // If the current subtree contains ALL flagged nodes in the entire tree,
        // then the current node is the root of a subtree covering every flagged device.
        //
        // Since neither child already had such a subtree, the current node is the
        // deepest (smallest) valid root for this branch.
        if (currentSubtreeFlaggedCount == totalFlagged) {
            return new Result(currentSubtreeFlaggedCount, node);
        }

        // Step 8: Otherwise, this subtree does not yet contain all flagged nodes,
        // and no deeper answer was found below.
        return new Result(currentSubtreeFlaggedCount, null);
    }

    /**
     * Builds a binary tree from a level-order array representation where null means no node.
     *
     * Example:
     * [10, 5, 15, 2, 7, null, 20]
     *
     * This helper is used only for demonstration in main.
     *
     * @param values level-order node values, with null representing missing children
     * @return the root of the constructed binary tree
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public static TreeNode buildTree(Integer[] values) {
        if (values == null || values.length == 0 || values[0] == null) {
            return null;
        }

        TreeNode root = new TreeNode(values[0]);
        Queue<TreeNode> queue = new LinkedList<>();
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
     * Demonstrates the solution on the sample inputs from the problem statement.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(1) for the fixed demo size, excluding tree construction details
     * Space complexity: O(1) for the fixed demo size, excluding tree storage
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1:
        // Tree: [10,5,15,2,7,null,20]
        // Flagged: [2,7]
        // Expected output: 5
        Integer[] tree1 = {10, 5, 15, 2, 7, null, 20};
        TreeNode root1 = buildTree(tree1);
        List<Integer> flagged1 = Arrays.asList(2, 7);
        int answer1 = solution.findSmallestCoveringSubtreeRoot(root1, flagged1);
        System.out.println(answer1); // Expected: 5

        // Example 2:
        // Tree: [8,3,12,1,6,10,14,null,null,4,7]
        // Flagged: [4,7,10]
        // Expected output: 8
        Integer[] tree2 = {8, 3, 12, 1, 6, 10, 14, null, null, 4, 7};
        TreeNode root2 = buildTree(tree2);
        List<Integer> flagged2 = Arrays.asList(4, 7, 10);
        int answer2 = solution.findSmallestCoveringSubtreeRoot(root2, flagged2);
        System.out.println(answer2); // Expected: 8

        // Additional demonstration: exactly one flagged node
        // Expected output: 10
        List<Integer> flagged3 = Collections.singletonList(10);
        int answer3 = solution.findSmallestCoveringSubtreeRoot(root2, flagged3);
        System.out.println(answer3); // Expected: 10

        // Additional demonstration: no flagged nodes
        // Expected output: -1
        List<Integer> flagged4 = Collections.emptyList();
        int answer4 = solution.findSmallestCoveringSubtreeRoot(root2, flagged4);
        System.out.println(answer4); // Expected: -1
    }
}