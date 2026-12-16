/*
Title: Find the Closest Open Gate in a Facility Tree
Difficulty: Medium
Topic: Trees

Problem Description:
A secure facility is modeled as a binary tree. Each room is represented by a node with a unique integer id, and each node has references to its left and right child rooms. Some rooms contain an emergency gate that is currently open. You are given the root of the tree, the id of a starting room, and a list of room ids that contain open gates.

Your task is to return the id of the open gate that can be reached from the starting room using the fewest number of edges. Movement is allowed both downward to children and upward to a parent, so the shortest route is not restricted to the starting room's subtree. If multiple open gates are tied for the same minimum distance, return the one with the smallest room id. If the starting room itself is an open gate, return its id.

You may assume the starting room id exists in the tree, and every gate id in the list also exists in the tree. The tree can be large, so your solution should be efficient.

Constraints:
- The number of nodes in the tree is in the range [1, 100000].
- Node ids are unique integers in the range [1, 10^9].
- The number of open gates is in the range [1, n].
- The tree is a valid binary tree.

Example 1:
Input: root = [10,5,15,2,7,null,20], start = 7, openGates = [2,20]
Output: 2
Explanation: From room 7, the path to gate 2 is 7 -> 5 -> 2, which uses 2 edges. The path to gate 20 is 7 -> 5 -> 10 -> 15 -> 20, which uses 4 edges.

Example 2:
Input: root = [8,4,12,1,6,10,14,null,null,5,7], start = 6, openGates = [5,7,10]
Output: 5
Explanation: Gate 5 is 1 edge away from room 6, and gate 7 is also 1 edge away. Since there is a tie in distance, return the smaller id, which is 5.
*/

using System;
using System.Collections.Generic;

public class TreeNode
{
    public int val;
    public TreeNode? left;
    public TreeNode? right;

    public TreeNode(int val = 0, TreeNode? left = null, TreeNode? right = null)
    {
        this.val = val;
        this.left = left;
        this.right = right;
    }
}

public class Solution
{
    /*
    Time Complexity: O(n + g)
    - O(n) to traverse the tree once and build parent references / locate the start node
    - O(g) to build the hash set of open gate ids
    - O(n) worst-case BFS from the start node across the tree
    Overall this is O(n + g), which is O(n) when g <= n

    Space Complexity: O(n + g)
    - O(n) for the parent map
    - O(n) for the BFS visited set and queue in the worst case
    - O(g) for the open gate set
    */
    public int FindClosestOpenGate(TreeNode root, int start, IList<int> openGates)
    {
        // Step 1:
        // Convert the list of open gate ids into a HashSet.
        //
        // Why?
        // We need to repeatedly ask:
        // "Is this current node an open gate?"
        //
        // A HashSet gives average O(1) lookup time, which is much faster than scanning
        // a list every time during BFS.
        var gateSet = new HashSet<int>(openGates);

        // Step 2:
        // Traverse the tree once to build a mapping from each node to its parent.
        //
        // Why is this necessary?
        // The tree nodes only directly point downward (left and right children).
        // But the problem allows movement both:
        // - downward to children
        // - upward to parent
        //
        // So we must create parent links ourselves.
        //
        // During this same traversal, we will also locate the actual TreeNode whose id == start.
        var parent = new Dictionary<TreeNode, TreeNode?>();
        TreeNode? startNode = null;

        // We use a queue for a standard breadth-first traversal of the tree.
        var buildQueue = new Queue<TreeNode>();
        buildQueue.Enqueue(root);
        parent[root] = null;

        while (buildQueue.Count > 0)
        {
            var current = buildQueue.Dequeue();

            // If this is the starting room, remember its node reference.
            if (current.val == start)
            {
                startNode = current;
            }

            // If a left child exists, record its parent and continue traversal.
            if (current.left != null)
            {
                parent[current.left] = current;
                buildQueue.Enqueue(current.left);
            }

            // If a right child exists, record its parent and continue traversal.
            if (current.right != null)
            {
                parent[current.right] = current;
                buildQueue.Enqueue(current.right);
            }
        }

        // The problem guarantees the start id exists in the tree,
        // but we still guard against null for safety and clarity.
        if (startNode == null)
        {
            throw new InvalidOperationException("Start node was not found in the tree.");
        }

        // Step 3:
        // If the starting room itself is already an open gate, return it immediately.
        //
        // Why?
        // Its distance is 0 edges, and no other gate can be closer than distance 0.
        if (gateSet.Contains(startNode.val))
        {
            return startNode.val;
        }

        // Step 4:
        // Run BFS starting from the start node.
        //
        // Why BFS?
        // BFS explores nodes level by level:
        // - first all nodes at distance 1
        // - then all nodes at distance 2
        // - then all nodes at distance 3
        // and so on.
        //
        // That means the first level where we find any open gate is guaranteed to be
        // the minimum possible distance.
        //
        // However, there is one extra rule:
        // If multiple gates are tied at the same minimum distance, return the smallest id.
        //
        // So for each BFS level, we must inspect all nodes in that level and choose the
        // smallest gate id among them.
        var bfsQueue = new Queue<TreeNode>();
        var visited = new HashSet<TreeNode>();

        bfsQueue.Enqueue(startNode);
        visited.Add(startNode);

        while (bfsQueue.Count > 0)
        {
            // Step 5:
            // Process exactly one BFS "layer" at a time.
            //
            // The number of nodes currently in the queue is exactly the number of nodes
            // at the current distance from the start.
            int levelSize = bfsQueue.Count;

            // This variable will store the smallest gate id found in the current layer.
            // If no gate is found in this layer, it remains int.MaxValue.
            int bestGateAtThisDistance = int.MaxValue;

            for (int i = 0; i < levelSize; i++)
            {
                var current = bfsQueue.Dequeue();

                // Step 6:
                // Check whether the current node is an open gate.
                //
                // If it is, we do NOT return immediately, because there may be another gate
                // in the same BFS layer with a smaller id, and ties must be broken by id.
                if (gateSet.Contains(current.val))
                {
                    bestGateAtThisDistance = Math.Min(bestGateAtThisDistance, current.val);
                }

                // Step 7:
                // Add all valid neighbors of the current node.
                //
                // In this transformed view of the tree, each node can have up to 3 neighbors:
                // - left child
                // - right child
                // - parent
                //
                // We only add neighbors that have not been visited yet.
                //
                // Why do we need a visited set?
                // Because once parent links are introduced, the structure behaves like an
                // undirected graph. Without visited tracking, we could bounce forever:
                // child -> parent -> child -> parent ...
                if (current.left != null && visited.Add(current.left))
                {
                    bfsQueue.Enqueue(current.left);
                }

                if (current.right != null && visited.Add(current.right))
                {
                    bfsQueue.Enqueue(current.right);
                }

                if (parent[current] != null && visited.Add(parent[current]!))
                {
                    bfsQueue.Enqueue(parent[current]!);
                }
            }

            // Step 8:
            // After finishing the entire current BFS layer:
            // - if we found at least one gate in this layer,
            //   then this layer represents the minimum distance
            //   and bestGateAtThisDistance is the smallest id among tied gates.
            if (bestGateAtThisDistance != int.MaxValue)
            {
                return bestGateAtThisDistance;
            }
        }

        // The problem guarantees at least one open gate exists and all gate ids are in the tree,
        // so in valid input we should never reach this line.
        throw new InvalidOperationException("No open gate could be found, which contradicts the problem constraints.");
    }
}

// Demo code

// Example 1:
// Tree: [10,5,15,2,7,null,20]
// start = 7
// openGates = [2,20]
// Expected output: 2
var root1 = new TreeNode(10);
root1.left = new TreeNode(5);
root1.right = new TreeNode(15);
root1.left.left = new TreeNode(2);
root1.left.right = new TreeNode(7);
root1.right.right = new TreeNode(20);

var solution = new Solution();
int result1 = solution.FindClosestOpenGate(root1, 7, new List<int> { 2, 20 });
Console.WriteLine(result1);

// Example 2:
// Tree: [8,4,12,1,6,10,14,null,null,5,7]
// start = 6
// openGates = [5,7,10]
// Expected output: 5
var root2 = new TreeNode(8);
root2.left = new TreeNode(4);
root2.right = new TreeNode(12);
root2.left.left = new TreeNode(1);
root2.left.right = new TreeNode(6);
root2.right.left = new TreeNode(10);
root2.right.right = new TreeNode(14);
root2.left.right.left = new TreeNode(5);
root2.left.right.right = new TreeNode(7);

int result2 = solution.FindClosestOpenGate(root2, 6, new List<int> { 5, 7, 10 });
Console.WriteLine(result2);

// Additional quick check:
// If the start node itself is an open gate, answer should be the start id immediately.
var root3 = new TreeNode(1, new TreeNode(2), new TreeNode(3));
int result3 = solution.FindClosestOpenGate(root3, 2, new List<int> { 2, 3 });
Console.WriteLine(result3);