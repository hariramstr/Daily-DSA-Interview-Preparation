import java.util.*;

/*
Problem Title: Find the Deepest Locked Folder With All Keys Present

Problem Description:
You are given the root of a file-system tree. Each node represents a folder and has a unique integer id,
a boolean value locked, and zero or more child folders. Some folder ids also appear in a list keys,
meaning you currently possess the key for that folder.

A folder is considered accessible if every locked folder on the path from the root to that folder,
including the folder itself if it is locked, has its id present in keys. Unlocked folders do not require keys.

Your task is to return the id of the deepest accessible locked folder such that every locked folder in its
entire subtree is also accessible using the same set of keys. In other words, once you enter that folder,
there must be no locked descendant anywhere below it that is missing a key. If multiple folders satisfy
the condition at the same maximum depth, return the one with the smallest id. If no locked folder satisfies
the condition, return -1.

This problem is useful for modeling permission checks in hierarchical systems where a user can only safely
operate inside a subtree if no inaccessible locked folder exists below the chosen starting point.

Constraints:
- The number of nodes in the tree is between 1 and 100000.
- Each folder id is unique and is in the range [1, 10^9].
- The tree is rooted and acyclic.
- Each node has fields: id, locked, and children.
- 0 <= keys.length <= 100000.
- keys may be given in any order.
- Your solution should run in O(n) or O(n log n) time.

Example 1:
Input:
root = {
  id: 10, locked: false, children: [
    { id: 4, locked: true, children: [
      { id: 8, locked: false, children: [] },
      { id: 9, locked: true, children: [] }
    ]},
    { id: 6, locked: true, children: [] }
  ]
}
keys = [4, 6, 9]
Output: 9

Explanation:
Folders 4, 9, and 6 are all accessible because each locked folder on their root-to-node path has a key.
Folder 4 is locked and every locked folder in its subtree also has a key, so it qualifies.
Folder 9 is deeper and also qualifies.
The deepest qualifying locked folder is 9.

Example 2:
Input:
root = {
  id: 1, locked: false, children: [
    { id: 2, locked: true, children: [
      { id: 5, locked: true, children: [] }
    ]},
    { id: 3, locked: true, children: [
      { id: 7, locked: false, children: [] }
    ]}
  ]
}
keys = [2]
Output: -1

Explanation:
Folder 2 is accessible, but its subtree contains locked folder 5 and you do not have key 5, so 2 does not qualify.
Folder 3 is locked and inaccessible because key 3 is missing.
No locked folder satisfies the requirement, so return -1.
*/

public class Solution {

    /**
     * Basic tree node representing a folder in the file system.
     */
    public static class Folder {
        int id;
        boolean locked;
        List<Folder> children;

        /**
         * Creates a folder node.
         *
         * @param id unique folder id
         * @param locked whether this folder is locked
         */
        public Folder(int id, boolean locked) {
            this.id = id;
            this.locked = locked;
            this.children = new ArrayList<>();
        }

        /**
         * Adds a child folder and returns this node to allow chaining.
         *
         * @param child child folder to add
         * @return this folder
         *
         * Time complexity: O(1)
         * Space complexity: O(1)
         */
        public Folder addChild(Folder child) {
            this.children.add(child);
            return this;
        }
    }

    /**
     * Internal frame used to simulate recursive DFS iteratively.
     * This avoids stack overflow on very deep trees.
     */
    private static class Frame {
        Folder node;
        int depth;
        boolean pathAccessible;
        boolean entered;
        boolean subtreeAllLockedHaveKeys;

        Frame(Folder node, int depth, boolean pathAccessible) {
            this.node = node;
            this.depth = depth;
            this.pathAccessible = pathAccessible;
            this.entered = false;
            this.subtreeAllLockedHaveKeys = true;
        }
    }

    private int bestId;
    private int bestDepth;

    /**
     * Finds the id of the deepest accessible locked folder such that every locked folder
     * in its entire subtree also has its key present.
     *
     * Core idea:
     * 1. A locked node is accessible only if every locked node on the path from root to it has a key.
     * 2. A node's subtree is "safe" if every locked node anywhere in that subtree has a key.
     * 3. Therefore, a node qualifies if:
     *    - it is locked
     *    - it is accessible from the root
     *    - every locked node in its subtree has a key
     * 4. Among all qualifying nodes, choose the deepest one.
     *    If depths tie, choose the smallest id.
     *
     * We compute this in one iterative post-order traversal:
     * - While going down, we compute whether the current path is accessible.
     * - While coming back up, we combine child results to know whether the entire subtree
     *   contains only locked nodes whose keys are present.
     *
     * @param root the root of the folder tree
     * @param keys array of folder ids for which we currently possess keys
     * @return the id of the deepest qualifying locked folder, or -1 if none exists
     *
     * Time complexity: O(n + k), where n is the number of folders and k is keys.length
     * Space complexity: O(n + k) in the worst case due to the explicit stack and key set
     */
    public int findDeepestLockedFolder(Folder root, int[] keys) {
        if (root == null) {
            return -1;
        }

        // Convert keys into a HashSet so that checking "do we have the key for this id?"
        // becomes O(1) average time.
        Set<Integer> keySet = new HashSet<>();
        for (int key : keys) {
            keySet.add(key);
        }

        // These fields track the best answer found so far.
        // bestDepth starts at -1 so that any valid locked node at depth 0 or more can replace it.
        bestId = -1;
        bestDepth = -1;

        // We use an explicit stack to perform DFS iteratively.
        // This is safer than recursion for up to 100000 nodes.
        Deque<Frame> stack = new ArrayDeque<>();
        stack.push(new Frame(root, 0, true));

        while (!stack.isEmpty()) {
            Frame current = stack.peek();

            if (!current.entered) {
                // First time we see this node.
                current.entered = true;

                // Determine whether the path from root to this node is accessible.
                // If the node is unlocked, accessibility stays the same as the parent path.
                // If the node is locked, then:
                //   - the parent path must already be accessible
                //   - and we must possess this node's key
                if (current.node.locked) {
                    current.pathAccessible = current.pathAccessible && keySet.contains(current.node.id);
                }

                // Push children onto the stack.
                // Each child inherits the accessibility status of the path up to the current node.
                for (Folder child : current.node.children) {
                    stack.push(new Frame(child, current.depth + 1, current.pathAccessible));
                }
            } else {
                // We are now finishing this node after all children have already been processed.
                stack.pop();

                // Start by checking this node itself for the subtree condition:
                // "every locked folder in this subtree has a key"
                //
                // If this node is unlocked, it does not impose any key requirement.
                // If this node is locked, then its own key must exist.
                boolean allLockedInThisSubtreeHaveKeys = !current.node.locked || keySet.contains(current.node.id);

                // Combine with all children's subtree results.
                // Because of the way we process nodes, each child has already computed its own
                // subtreeAllLockedHaveKeys value and contributed it to its parent before the parent finishes.
                allLockedInThisSubtreeHaveKeys = allLockedInThisSubtreeHaveKeys && current.subtreeAllLockedHaveKeys;

                // A node qualifies if:
                // 1. it is locked
                // 2. it is accessible from the root
                // 3. every locked node in its subtree has a key
                if (current.node.locked && current.pathAccessible && allLockedInThisSubtreeHaveKeys) {
                    // Update answer using the problem's tie-breaking rules:
                    // - prefer greater depth
                    // - if same depth, prefer smaller id
                    if (current.depth > bestDepth ||
                        (current.depth == bestDepth && (bestId == -1 || current.node.id < bestId))) {
                        bestDepth = current.depth;
                        bestId = current.node.id;
                    }
                }

                // Pass this node's subtree result up to its parent, if a parent exists.
                if (!stack.isEmpty()) {
                    Frame parent = stack.peek();

                    // Parent's subtree is valid only if all of its children's subtrees are valid.
                    parent.subtreeAllLockedHaveKeys =
                            parent.subtreeAllLockedHaveKeys && allLockedInThisSubtreeHaveKeys;
                }
            }
        }

        return bestId;
    }

    /**
     * Builds the first sample tree from the problem statement.
     *
     * Tree:
     * 10 (unlocked)
     * ├── 4 (locked)
     * │   ├── 8 (unlocked)
     * │   └── 9 (locked)
     * └── 6 (locked)
     *
     * @return root of sample tree 1
     *
     * Time complexity: O(1)
     * Space complexity: O(1)
     */
    public static Folder buildSampleTree1() {
        Folder root = new Folder(10, false);
        Folder node4 = new Folder(4, true);
        Folder node8 = new Folder(8, false);
        Folder node9 = new Folder(9, true);
        Folder node6 = new Folder(6, true);

        node4.addChild(node8).addChild(node9);
        root.addChild(node4).addChild(node6);

        return root;
    }

    /**
     * Builds the second sample tree from the problem statement.
     *
     * Tree:
     * 1 (unlocked)
     * ├── 2 (locked)
     * │   └── 5 (locked)
     * └── 3 (locked)
     *     └── 7 (unlocked)
     *
     * @return root of sample tree 2
     *
     * Time complexity: O(1)
     * Space complexity: O(1)
     */
    public static Folder buildSampleTree2() {
        Folder root = new Folder(1, false);
        Folder node2 = new Folder(2, true);
        Folder node5 = new Folder(5, true);
        Folder node3 = new Folder(3, true);
        Folder node7 = new Folder(7, false);

        node2.addChild(node5);
        node3.addChild(node7);
        root.addChild(node2).addChild(node3);

        return root;
    }

    /**
     * Demonstrates the solution on the sample inputs from the problem statement.
     *
     * Expected outputs:
     * - Example 1: 9
     * - Example 2: -1
     *
     * @param args command-line arguments (unused)
     *
     * Time complexity: O(n + k) across the demonstrated examples
     * Space complexity: O(n + k)
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        Folder root1 = buildSampleTree1();
        int[] keys1 = {4, 6, 9};
        int result1 = solution.findDeepestLockedFolder(root1, keys1);
        System.out.println(result1); // Expected: 9

        Folder root2 = buildSampleTree2();
        int[] keys2 = {2};
        int result2 = solution.findDeepestLockedFolder(root2, keys2);
        System.out.println(result2); // Expected: -1

        // Additional quick tie-break example:
        // Root unlocked, two locked children at same depth, both valid.
        // We should return the smaller id.
        Folder root3 = new Folder(100, false);
        root3.addChild(new Folder(20, true));
        root3.addChild(new Folder(10, true));
        int[] keys3 = {10, 20};
        int result3 = solution.findDeepestLockedFolder(root3, keys3);
        System.out.println(result3); // Expected: 10
    }
}