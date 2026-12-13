/*
Title: Find the Lowest Common Folder With Required File Types
Difficulty: Medium
Topic: Trees

Problem Description:
You are given the root of a file-system tree. Each node represents a folder and stores a list of file types that appear directly inside that folder, such as ["pdf", "img", "txt"]. Child nodes represent subfolders. You are also given a list of required file types.

A folder is called complete if, within its entire subtree (the folder itself plus all descendants), every required file type appears at least once. Your task is to return the value of the deepest folder that is complete. If multiple complete folders exist at the same deepest depth, return the one that appears first in a standard left-to-right DFS traversal. If no folder is complete, return -1.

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

Key Idea:
Because the number of required file types is at most 20, we can map each required file type
to one bit in an integer bitmask. Then:
- A folder's direct files contribute some bits.
- A subtree's full set of required file types is the bitwise OR of:
  - the folder's own bits
  - all child subtree bitmasks

A folder is complete if its subtree bitmask equals the "all required bits present" mask.

To satisfy the tie-breaking rule:
- We want the deepest complete folder.
- If multiple complete folders are at the same depth, we want the one visited first in a standard
  left-to-right DFS traversal.
- A postorder DFS that processes children from left to right naturally preserves this:
  we only replace the answer when we find a strictly deeper complete folder.
  For equal depth, we keep the earlier one already found.
*/

using System;
using System.Collections.Generic;

public class FolderNode
{
    public int Id;
    public List<string> Files;
    public List<FolderNode> Children;

    public FolderNode(int id, List<string>? files = null, List<FolderNode>? children = null)
    {
        Id = id;
        Files = files ?? new List<string>();
        Children = children ?? new List<FolderNode>();
    }
}

public class Solution
{
    private Dictionary<string, int> _requiredIndex = new();
    private int _allRequiredMask;
    private int _bestId;
    private int _bestDepth;

    /*
    Time Complexity:
    O(N + F + R)
    where:
    - N = number of folders/nodes
    - F = total number of file type entries across all folders
    - R = number of required file types

    Explanation:
    - We build a dictionary for required file types in O(R).
    - We visit each folder exactly once in DFS, so O(N).
    - Across the entire tree, each file entry is examined once, so O(F).
    - Bitmask merge operations are O(1) because requiredFileTypes.length <= 20.

    Space Complexity:
    O(H + R)
    where:
    - H = height of the tree due to recursion stack
    - R = dictionary storing required file type -> bit position

    Note:
    In the worst case of a very deep tree, recursive DFS may risk stack overflow in practice.
    For interview clarity and beginner-friendliness, this recursive solution is presented because
    it is the most natural way to explain subtree aggregation. The algorithmic idea remains linear.
    */
    public int FindLowestCommonFolderWithRequiredFileTypes(FolderNode root, IList<string> requiredFileTypes)
    {
        // Step 1:
        // Build a mapping from each required file type string to a bit position.
        //
        // Why do this?
        // We want a very compact and very fast way to represent:
        // "Which required file types are present in this subtree?"
        //
        // Since there are at most 20 required file types, we can use one integer bitmask:
        // - bit 0 means requiredFileTypes[0] is present
        // - bit 1 means requiredFileTypes[1] is present
        // - ...
        //
        // Example:
        // requiredFileTypes = ["pdf", "img"]
        // then:
        // "pdf" -> bit 0
        // "img" -> bit 1
        // subtree containing both becomes binary 11, which is decimal 3.
        _requiredIndex = new Dictionary<string, int>(requiredFileTypes.Count);
        for (int i = 0; i < requiredFileTypes.Count; i++)
        {
            // If duplicates ever appeared in input, this keeps the first mapping.
            // The problem statement implies a normal list of required types, so this is safe.
            if (!_requiredIndex.ContainsKey(requiredFileTypes[i]))
            {
                _requiredIndex[requiredFileTypes[i]] = i;
            }
        }

        // Step 2:
        // Build the target mask that means "all required file types are present".
        //
        // If there are k required file types, then:
        // allRequiredMask = (1 << k) - 1
        //
        // Example:
        // k = 2 -> binary 11
        // k = 3 -> binary 111
        _allRequiredMask = (1 << _requiredIndex.Count) - 1;

        // Step 3:
        // Initialize the best answer tracking variables.
        //
        // _bestId stores the folder ID of the best complete folder found so far.
        // _bestDepth stores its depth.
        //
        // We use -1 initially to mean "no complete folder found yet".
        _bestId = -1;
        _bestDepth = -1;

        // Step 4:
        // Run DFS from the root.
        //
        // The DFS returns the bitmask of required file types found in each subtree.
        // While returning from recursion, we can determine whether the current folder is complete.
        Dfs(root, 0);

        // Step 5:
        // Return the best folder ID found, or -1 if none was complete.
        return _bestId;
    }

    private int Dfs(FolderNode node, int depth)
    {
        // This variable will accumulate all required file types found in the current node's subtree.
        //
        // It starts with the current folder's own direct files,
        // then we OR in the masks returned by each child.
        int subtreeMask = 0;

        // Step A:
        // Process the files directly inside the current folder.
        //
        // For each file type:
        // - If it is one of the required file types, set its corresponding bit.
        // - If it is not required, ignore it because it does not affect completeness.
        //
        // Why is this enough?
        // Because the problem only asks whether each required type appears at least once.
        // We do not care how many times it appears.
        foreach (var fileType in node.Files)
        {
            if (_requiredIndex.TryGetValue(fileType, out int bitIndex))
            {
                subtreeMask |= (1 << bitIndex);
            }
        }

        // Step B:
        // Recursively process children from left to right.
        //
        // This order is important for the tie-breaking rule:
        // if multiple complete folders exist at the same deepest depth,
        // we must return the one that appears first in a standard left-to-right DFS traversal.
        //
        // By visiting children in their natural left-to-right order and only updating the answer
        // when we find a STRICTLY deeper complete folder, the first complete folder encountered
        // at a given depth will remain the chosen one.
        foreach (var child in node.Children)
        {
            int childMask = Dfs(child, depth + 1);

            // Merge the child's subtree information into the current subtree.
            //
            // Bitwise OR means:
            // if a required type appears in either the current folder or the child subtree,
            // then it appears in the combined subtree.
            subtreeMask |= childMask;
        }

        // Step C:
        // After processing all descendants, subtreeMask now represents all required file types
        // present anywhere in this folder's entire subtree.
        //
        // The folder is complete if subtreeMask contains every required bit.
        // Since subtreeMask only tracks required bits, equality with _allRequiredMask is enough.
        if (subtreeMask == _allRequiredMask)
        {
            // Step D:
            // Update the best answer if this folder is deeper than the current best.
            //
            // Why only "deeper than" and not "deeper than or equal to"?
            // Because for equal depth, we must keep the one that appears first in left-to-right DFS.
            // The earlier one would already have been recorded, so we should NOT replace it.
            if (depth > _bestDepth)
            {
                _bestDepth = depth;
                _bestId = node.Id;
            }
        }

        // Step E:
        // Return the subtree bitmask to the parent so the parent can build its own subtree result.
        return subtreeMask;
    }
}

// ------------------------------------------------------------
// Demo code
// ------------------------------------------------------------

// Example 1:
// root = {
//   id: 1, files: ["log"], children: [
//     { id: 2, files: ["pdf"], children: [
//       { id: 4, files: ["img"], children: [] }
//     ]},
//     { id: 3, files: ["txt"], children: [] }
//   ]
// }
// requiredFileTypes = ["pdf", "img"]
// Expected output: 2
var root1 = new FolderNode(
    1,
    new List<string> { "log" },
    new List<FolderNode>
    {
        new FolderNode(
            2,
            new List<string> { "pdf" },
            new List<FolderNode>
            {
                new FolderNode(4, new List<string> { "img" }, new List<FolderNode>())
            }
        ),
        new FolderNode(3, new List<string> { "txt" }, new List<FolderNode>())
    }
);

var required1 = new List<string> { "pdf", "img" };

var solution = new Solution();
int result1 = solution.FindLowestCommonFolderWithRequiredFileTypes(root1, required1);
Console.WriteLine(result1); // 2

// Example 2:
// root = {
//   id: 10, files: [], children: [
//     { id: 11, files: ["csv"], children: [] },
//     { id: 12, files: ["json"], children: [
//       { id: 13, files: ["csv"], children: [] }
//     ]}
//   ]
// }
// requiredFileTypes = ["csv", "json"]
// Expected output: 12
var root2 = new FolderNode(
    10,
    new List<string>(),
    new List<FolderNode>
    {
        new FolderNode(11, new List<string> { "csv" }, new List<FolderNode>()),
        new FolderNode(
            12,
            new List<string> { "json" },
            new List<FolderNode>
            {
                new FolderNode(13, new List<string> { "csv" }, new List<FolderNode>())
            }
        )
    }
);

var required2 = new List<string> { "csv", "json" };

int result2 = solution.FindLowestCommonFolderWithRequiredFileTypes(root2, required2);
Console.WriteLine(result2); // 12

// Additional demo: no complete folder
var root3 = new FolderNode(
    100,
    new List<string> { "pdf" },
    new List<FolderNode>
    {
        new FolderNode(101, new List<string> { "log" }, new List<FolderNode>()),
        new FolderNode(102, new List<string> { "txt" }, new List<FolderNode>())
    }
);

var required3 = new List<string> { "pdf", "img" };
int result3 = solution.FindLowestCommonFolderWithRequiredFileTypes(root3, required3);
Console.WriteLine(result3); // -1