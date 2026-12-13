import java.util.*;

/*
Problem Title: Find the Lowest Common Folder With Required File Types

Problem Description:
You are given the root of a file-system tree. Each node represents a folder and stores a list
of file types that appear directly inside that folder, such as ["pdf", "img", "txt"].
Child nodes represent subfolders. You are also given a list of required file types.

A folder is called complete if, within its entire subtree (the folder itself plus all descendants),
every required file type appears at least once. Your task is to return the value of the deepest
folder that is complete. If multiple complete folders exist at the same deepest depth, return the
one that appears first in a standard left-to-right DFS traversal. If no folder is complete, return -1.

Implement a function that determines this folder efficiently.

A node has the structure:
- id: unique integer folder ID
- files: list of strings representing file types directly in that folder
- children: list of child folder nodes

Constraints:
- The number of folders is in the range [1, 10^5]
- The total number of file type entries across all folders is at most 2 * 10^5
- 1 <= requiredFileTypes.length <= 20
- Each file type string has length between 1 and 10
- Folder IDs are unique
- The tree is rooted and acyclic

Example 1:
Input:
root = {
  id: 1, files: ["log"], children: [
    { id: 2, files: ["pdf"], children: [
      { id: 4, files: ["img"], children: [] }
    ]},
    { id: 3, files: ["txt"], children: [] }
  ]
}
requiredFileTypes = ["pdf", "img"]
Output: 2

Explanation:
Folder 2's subtree contains both "pdf" and "img", so it is complete.
Folder 4 is missing "pdf", and folder 1 is also complete but not as deep as folder 2.

Example 2:
Input:
root = {
  id: 10, files: [], children: [
    { id: 11, files: ["csv"], children: [] },
    { id: 12, files: ["json"], children: [
      { id: 13, files: ["csv"], children: [] }
    ]}
  ]
}
requiredFileTypes = ["csv", "json"]
Output: 12

Explanation:
Folder 12's subtree contains both required file types.
Folder 10 also contains both through its descendants, but folder 12 is deeper.
Folder 11 is missing "json".

Approach Summary:
Because the number of required file types is at most 20, we can map each required type to one bit
inside an integer bitmask.

For every folder, we want to know:
- Which required file types appear anywhere in its subtree.

If a folder's subtree bitmask contains all required bits, then that folder is complete.

To satisfy the "deepest folder" requirement efficiently:
- We perform one post-order DFS traversal.
- For each node, we combine:
  1. the bitmask from files directly inside the folder
  2. the bitmasks returned by all children
- After computing the subtree bitmask for the current folder, we check whether it is complete.
- If it is complete and deeper than the best answer seen so far, we update the answer.
- If it is complete at the same depth as the current best, we do NOT replace the answer,
  because the first one encountered in left-to-right DFS order must win.
  Since DFS visits left children before right children, the first complete node found at that depth
  is exactly the correct tie-break result.

This yields a linear-time solution in the size of the tree plus total file entries.
*/

public class Solution {

    /**
     * Tree node representing a folder in the file system.
     */
    public static class FolderNode {
        int id;
        List<String> files;
        List<FolderNode> children;

        /**
         * Constructs a folder node.
         *
         * @param id unique folder ID
         * @param files file types directly inside this folder
         * @param children child folders
         */
        public FolderNode(int id, List<String> files, List<FolderNode> children) {
            this.id = id;
            this.files = files != null ? files : new ArrayList<>();
            this.children = children != null ? children : new ArrayList<>();
        }
    }

    /**
     * Small helper object used to store the best answer found so far during DFS.
     */
    private static class BestAnswer {
        int bestId = -1;
        int bestDepth = -1;
    }

    /**
     * Finds the deepest folder whose subtree contains all required file types.
     * If multiple such folders exist at the same deepest depth, the one that appears first
     * in standard left-to-right DFS order is returned.
     *
     * Algorithm:
     * 1. Map each required file type to a bit position.
     * 2. Run a post-order DFS:
     *    - Build a bitmask for the current folder's own files.
     *    - Recursively merge child subtree masks using bitwise OR.
     *    - If the final subtree mask contains all required bits, this folder is complete.
     * 3. Track the deepest complete folder found so far.
     *
     * @param root the root of the folder tree
     * @param requiredFileTypes list of required file types
     * @return the ID of the deepest complete folder, or -1 if no folder is complete
     *
     * Time complexity: O(N + F), where N is the number of folders and F is the total number
     * of file type entries across all folders.
     * Space complexity: O(H + R), where H is the tree height due to recursion stack and
     * R is the number of required file types (at most 20).
     */
    public int findLowestCommonFolderWithRequiredFileTypes(FolderNode root, List<String> requiredFileTypes) {
        if (root == null || requiredFileTypes == null || requiredFileTypes.isEmpty()) {
            return -1;
        }

        // Map each required file type to a unique bit index.
        // Example:
        // required = ["pdf", "img", "txt"]
        // mapping:
        // "pdf" -> 0
        // "img" -> 1
        // "txt" -> 2
        //
        // Then a subtree containing {"pdf", "txt"} would have mask:
        // 1<<0 | 1<<2 = 101(binary)
        Map<String, Integer> bitIndex = new HashMap<>();
        for (int i = 0; i < requiredFileTypes.size(); i++) {
            bitIndex.put(requiredFileTypes.get(i), i);
        }

        // This mask has all required bits set to 1.
        // If requiredFileTypes.size() == 2, then allRequiredMask = 11(binary) = 3.
        int allRequiredMask = (1 << requiredFileTypes.size()) - 1;

        BestAnswer best = new BestAnswer();

        // Start DFS from depth 0 at the root.
        dfs(root, 0, bitIndex, allRequiredMask, best);

        return best.bestId;
    }

    /**
     * Performs a post-order DFS and returns the bitmask of required file types found
     * anywhere in the current node's subtree.
     *
     * Why post-order?
     * We must know what each child subtree contains before we can determine what the
     * current node's entire subtree contains.
     *
     * Detailed logic for each node:
     * 1. Start with mask = 0.
     * 2. Add bits for required file types found directly in this folder.
     * 3. Visit children from left to right and OR their subtree masks into the current mask.
     * 4. After merging all children, the mask now represents the entire subtree.
     * 5. If mask == allRequiredMask, this folder is complete.
     * 6. Update the global best answer only if this node is deeper than the current best.
     *    If depths are equal, do not update, because the first one encountered in DFS order
     *    must remain the answer.
     *
     * @param node current folder node
     * @param depth depth of the current node from the root
     * @param bitIndex mapping from required file type to bit position
     * @param allRequiredMask bitmask with all required bits set
     * @param best mutable holder for the best answer found so far
     * @return bitmask of required file types present in the current subtree
     *
     * Time complexity: O(size of subtree rooted at node + total file entries in that subtree)
     * across the full traversal, each node and file entry is processed once, so total is O(N + F).
     * Space complexity: O(H) recursion stack, where H is tree height.
     */
    private int dfs(FolderNode node, int depth, Map<String, Integer> bitIndex, int allRequiredMask, BestAnswer best) {
        // This integer will accumulate all required file types found in this node's subtree.
        int subtreeMask = 0;

        // Step 1: Process files directly inside the current folder.
        // We only care about file types that are in the required set.
        // Any non-required file type can be ignored safely.
        for (String fileType : node.files) {
            Integer bit = bitIndex.get(fileType);
            if (bit != null) {
                subtreeMask |= (1 << bit);
            }
        }

        // Step 2: Process children from left to right.
        // Left-to-right order matters because tie-breaking requires the first node
        // in standard DFS order when depths are equal.
        for (FolderNode child : node.children) {
            int childMask = dfs(child, depth + 1, bitIndex, allRequiredMask, best);
            subtreeMask |= childMask;
        }

        // Step 3: After combining own files and all child subtrees,
        // subtreeMask now fully describes which required file types exist
        // anywhere in this folder's subtree.
        //
        // If subtreeMask contains all required bits, this folder is complete.
        if (subtreeMask == allRequiredMask) {
            // Update only if this folder is deeper than the best one found so far.
            // If depth is equal, we intentionally keep the earlier one because DFS
            // visits nodes in the required tie-breaking order.
            if (depth > best.bestDepth) {
                best.bestDepth = depth;
                best.bestId = node.id;
            }
        }

        return subtreeMask;
    }

    /**
     * Convenience helper to create a mutable list of strings.
     *
     * @param values string values to place in the list
     * @return a new ArrayList containing the provided values
     *
     * Time complexity: O(k), where k is the number of input strings.
     * Space complexity: O(k).
     */
    public static List<String> list(String... values) {
        return new ArrayList<>(Arrays.asList(values));
    }

    /**
     * Demonstrates the solution using the sample inputs from the problem statement.
     *
     * Example 1 expected output: 2
     * Example 2 expected output: 12
     *
     * @param args command-line arguments (unused)
     *
     * Time complexity: O(1) for the fixed demo setup, excluding the algorithm calls.
     * Space complexity: O(1) auxiliary, excluding the constructed sample trees.
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // -----------------------------
        // Example 1
        // Tree:
        // 1["log"]
        // ├── 2["pdf"]
        // │   └── 4["img"]
        // └── 3["txt"]
        //
        // Required: ["pdf", "img"]
        //
        // Subtree masks:
        // node 4 -> {"img"} => incomplete
        // node 2 -> {"pdf","img"} => complete
        // node 3 -> {"txt"} but txt is not required => incomplete
        // node 1 -> {"pdf","img"} through descendants => complete
        //
        // Deepest complete node is 2.
        FolderNode node4 = new FolderNode(4, list("img"), new ArrayList<>());
        FolderNode node2 = new FolderNode(2, list("pdf"), new ArrayList<>(List.of(node4)));
        FolderNode node3 = new FolderNode(3, list("txt"), new ArrayList<>());
        FolderNode root1 = new FolderNode(1, list("log"), new ArrayList<>(List.of(node2, node3)));

        int result1 = solution.findLowestCommonFolderWithRequiredFileTypes(root1, list("pdf", "img"));
        System.out.println(result1); // Expected: 2

        // -----------------------------
        // Example 2
        // Tree:
        // 10[]
        // ├── 11["csv"]
        // └── 12["json"]
        //     └── 13["csv"]
        //
        // Required: ["csv", "json"]
        //
        // Subtree masks:
        // node 11 -> {"csv"} => incomplete
        // node 13 -> {"csv"} => incomplete
        // node 12 -> {"json","csv"} => complete
        // node 10 -> {"csv","json"} => complete
        //
        // Deepest complete node is 12.
        FolderNode node11 = new FolderNode(11, list("csv"), new ArrayList<>());
        FolderNode node13 = new FolderNode(13, list("csv"), new ArrayList<>());
        FolderNode node12 = new FolderNode(12, list("json"), new ArrayList<>(List.of(node13)));
        FolderNode root2 = new FolderNode(10, new ArrayList<>(), new ArrayList<>(List.of(node11, node12)));

        int result2 = solution.findLowestCommonFolderWithRequiredFileTypes(root2, list("csv", "json"));
        System.out.println(result2); // Expected: 12

        // -----------------------------
        // Additional tie-break demonstration
        // Tree:
        // 100[]
        // ├── 101["a","b"]
        // └── 102["a","b"]
        //
        // Both 101 and 102 are complete at the same depth.
        // Left-to-right DFS sees 101 first, so answer should be 101.
        FolderNode node101 = new FolderNode(101, list("a", "b"), new ArrayList<>());
        FolderNode node102 = new FolderNode(102, list("a", "b"), new ArrayList<>());
        FolderNode root3 = new FolderNode(100, new ArrayList<>(), new ArrayList<>(List.of(node101, node102)));

        int result3 = solution.findLowestCommonFolderWithRequiredFileTypes(root3, list("a", "b"));
        System.out.println(result3); // Expected: 101

        // -----------------------------
        // Additional no-solution demonstration
        // Required file type never appears anywhere.
        FolderNode root4 = new FolderNode(200, list("x"), new ArrayList<>());
        int result4 = solution.findLowestCommonFolderWithRequiredFileTypes(root4, list("y"));
        System.out.println(result4); // Expected: -1
    }
}