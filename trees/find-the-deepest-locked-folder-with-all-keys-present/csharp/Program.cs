/*
Title: Find the Deepest Locked Folder With All Keys Present
Difficulty: Medium
Topic: Trees

Problem Description:
You are given the root of a file-system tree. Each node represents a folder and has a unique integer id, a boolean value locked, and zero or more child folders. Some folder ids also appear in a list keys, meaning you currently possess the key for that folder.

A folder is considered accessible if every locked folder on the path from the root to that folder, including the folder itself if it is locked, has its id present in keys. Unlocked folders do not require keys.

Your task is to return the id of the deepest accessible locked folder such that every locked folder in its entire subtree is also accessible using the same set of keys. In other words, once you enter that folder, there must be no locked descendant anywhere below it that is missing a key. If multiple folders satisfy the condition at the same maximum depth, return the one with the smallest id. If no locked folder satisfies the condition, return -1.

This problem is useful for modeling permission checks in hierarchical systems where a user can only safely operate inside a subtree if no inaccessible locked folder exists below the chosen starting point.

Constraints:
- The number of nodes in the tree is between 1 and 100000.
- Each node has fields: id, locked, and children.
- 0 <= keys.length <= 100000.
- The tree is rooted and acyclic.

Key observation:
A locked folder qualifies if BOTH of these are true:
1. The folder itself is accessible from the root.
2. Every locked folder anywhere in its subtree has a key.

Condition (2) is enough to guarantee that every locked descendant is accessible from this folder,
because the path from the candidate folder down to any descendant stays inside the subtree, and all
locked nodes on that path would then have keys. Condition (1) separately guarantees we can reach the
candidate itself from the root.

So we can compute:
- "pathAccessible": whether all locked nodes from root to current node have keys.
- "subtreeAllLockedHaveKeys": whether every locked node in the current subtree has a key.

Then a node is a valid answer if:
- node.locked == true
- pathAccessible == true
- subtreeAllLockedHaveKeys == true

Among all valid nodes, choose:
- maximum depth
- if tied, minimum id
*/

using System;
using System.Collections.Generic;

public class FolderNode
{
    public int id;
    public bool locked;
    public List<FolderNode> children;

    public FolderNode(int id, bool locked)
    {
        this.id = id;
        this.locked = locked;
        children = new List<FolderNode>();
    }
}

public class Solution
{
    /*
    Time Complexity: O(n)
    - We visit each node a constant number of times.
    - HashSet lookups for keys are O(1) average time.

    Space Complexity: O(n)
    - HashSet stores up to all keys.
    - Dictionaries store per-node depth, accessibility, and subtree result.
    - Stacks used for iterative DFS can also hold up to O(n) nodes.

    We intentionally use an iterative traversal instead of recursive DFS because the tree can contain
    up to 100000 nodes. Deep recursion could cause a stack overflow in C#.
    */
    public int FindDeepestLockedFolder(FolderNode root, int[] keys)
    {
        // Defensive check.
        // The problem guarantees at least one node, but this makes the method safer and easier to reuse.
        if (root == null)
        {
            return -1;
        }

        // Store all keys in a HashSet so we can quickly answer:
        // "Do we have the key for folder X?"
        // HashSet is the right choice because membership checks are O(1) on average.
        var keySet = new HashSet<int>(keys);

        // We need a post-order style computation for subtree information:
        // a parent's "subtreeAllLockedHaveKeys" depends on all children.
        //
        // Since we are avoiding recursion, we will do this in two phases:
        // 1. Iterative DFS to collect traversal order and compute:
        //    - depth of each node
        //    - path accessibility of each node
        // 2. Process nodes in reverse order so children are handled before parents.
        var stack = new Stack<FolderNode>();
        var order = new List<FolderNode>();

        // depth[node] = distance from root, where root depth is 0.
        var depth = new Dictionary<FolderNode, int>();

        // pathAccessible[node] = true if every locked node on the path root -> node has a key.
        var pathAccessible = new Dictionary<FolderNode, bool>();

        // Initialize traversal with root.
        stack.Push(root);
        depth[root] = 0;

        // Root accessibility:
        // - If root is unlocked, it is accessible regardless of keys.
        // - If root is locked, we must have its key.
        pathAccessible[root] = !root.locked || keySet.Contains(root.id);

        while (stack.Count > 0)
        {
            // Pop current node for DFS processing.
            var node = stack.Pop();

            // Save node in visitation order.
            // Later, reversing this order gives us children-before-parent processing.
            order.Add(node);

            // Explore children.
            foreach (var child in node.children)
            {
                // Child depth is parent depth + 1.
                depth[child] = depth[node] + 1;

                // Compute whether child is accessible from the root.
                //
                // Why this formula works:
                // - If the parent path is already inaccessible, then child is also inaccessible.
                // - If child is unlocked, it adds no new requirement.
                // - If child is locked, we must possess its key.
                bool childAccessible = pathAccessible[node] && (!child.locked || keySet.Contains(child.id));
                pathAccessible[child] = childAccessible;

                stack.Push(child);
            }
        }

        // subtreeAllLockedHaveKeys[node] = true if every locked node in node's entire subtree has a key.
        //
        // This is different from path accessibility:
        // - path accessibility looks upward from root to node.
        // - subtreeAllLockedHaveKeys looks downward from node through all descendants.
        var subtreeAllLockedHaveKeys = new Dictionary<FolderNode, bool>();

        // Best answer tracking.
        int bestId = -1;
        int bestDepth = -1;

        // Process in reverse DFS order so children are computed before parents.
        for (int i = order.Count - 1; i >= 0; i--)
        {
            var node = order[i];

            // Start by checking the current node itself.
            //
            // If the current node is locked, then for the subtree to be "fully key-covered",
            // we must have this node's key.
            // If the current node is unlocked, it imposes no key requirement.
            bool allLockedInThisSubtreeHaveKeys = !node.locked || keySet.Contains(node.id);

            // Now combine child subtree results.
            //
            // If any child subtree contains a locked node without a key,
            // then the current node's subtree also fails the requirement.
            foreach (var child in node.children)
            {
                if (!subtreeAllLockedHaveKeys[child])
                {
                    allLockedInThisSubtreeHaveKeys = false;
                    break;
                }
            }

            // Store the computed result for use by the parent.
            subtreeAllLockedHaveKeys[node] = allLockedInThisSubtreeHaveKeys;

            // A node is a valid candidate only if:
            // 1. It is locked.
            // 2. It is accessible from the root.
            // 3. Every locked node in its subtree has a key.
            //
            // Why all three are needed:
            // - If it is not locked, the problem says we only return a locked folder.
            // - If it is not accessible, we cannot even reach it.
            // - If its subtree is not fully key-covered, then there exists some locked descendant
            //   that would block safe operation inside this subtree.
            bool isValidCandidate =
                node.locked &&
                pathAccessible[node] &&
                subtreeAllLockedHaveKeys[node];

            if (isValidCandidate)
            {
                int currentDepth = depth[node];

                // Choose the deepest valid node.
                // If depths tie, choose the smaller id.
                if (currentDepth > bestDepth ||
                    (currentDepth == bestDepth && (bestId == -1 || node.id < bestId)))
                {
                    bestDepth = currentDepth;
                    bestId = node.id;
                }
            }
        }

        return bestId;
    }
}

// -------------------------
// Demo code
// -------------------------

var solution = new Solution();

// Example 1:
// root = {
//   id: 10, locked: false, children: [
//     { id: 4, locked: true, children: [
//       { id: 8, locked: false, children: [] },
//       { id: 9, locked: true, children: [] }
//     ]},
//     { id: 6, locked: true, children: [] }
//   ]
// }
// keys = [4, 6, 9]
// Expected output: 9
var root1 = new FolderNode(10, false);
var node4 = new FolderNode(4, true);
var node8 = new FolderNode(8, false);
var node9 = new FolderNode(9, true);
var node6 = new FolderNode(6, true);

root1.children.Add(node4);
root1.children.Add(node6);
node4.children.Add(node8);
node4.children.Add(node9);

int[] keys1 = { 4, 6, 9 };
int result1 = solution.FindDeepestLockedFolder(root1, keys1);
Console.WriteLine(result1);

// Example 2:
// root = {
//   id: 1, locked: false, children: [
//     { id: 2, locked: true, children: [
//       { id: 5, locked: true, children: [] }
//     ]},
//     { id: 3, locked: true, children: [
//       { id: 7, locked: false, children: [] }
//     ]}
//   ]
// }
// keys = [2]
// Expected output: -1
var root2 = new FolderNode(1, false);
var node2 = new FolderNode(2, true);
var node5 = new FolderNode(5, true);
var node3 = new FolderNode(3, true);
var node7 = new FolderNode(7, false);

root2.children.Add(node2);
root2.children.Add(node3);
node2.children.Add(node5);
node3.children.Add(node7);

int[] keys2 = { 2 };
int result2 = solution.FindDeepestLockedFolder(root2, keys2);
Console.WriteLine(result2);