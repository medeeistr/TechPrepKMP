package com.techprep.kmp.core

object TechPrepRepository {

    val problems: List<CodingProblem> = listOf(
        CodingProblem(
            id = "two-sum",
            title = "1. Two Sum",
            difficulty = Difficulty.EASY,
            category = "Arrays & Hashing",
            description = "Given an array of integers nums and an integer target, return indices of the two numbers such that they add up to target.\n\nYou may assume that each input would have exactly one solution, and you may not use the same element twice.",
            constraints = listOf(
                "2 <= nums.length <= 10^4",
                "-10^9 <= nums[i] <= 10^9",
                "Only one valid answer exists."
            ),
            examples = listOf(
                ProblemExample(
                    input = "nums =, target = 9",
                    output = "[0, 1]",
                    explanation = "nums[0] + nums[1] == 9, so we return [0, 1]."
                )
            ),
            starterCode = mapOf(
                ProgrammingLanguage.CPP to """
                    #include <vector>
                    #include <unordered_map>
                    using namespace std;

                    class Solution {
                    public:
                        vector<int> twoSum(vector<int>& nums, int target) {
                            // Write your solution here
                            return {};
                        }
                    };
                """.trimIndent(),
                ProgrammingLanguage.JAVA to """
                    import java.util.*;

                    class Solution {
                        public int[] twoSum(int[] nums, int target) {
                            // Write your solution here
                            return new int[]{};
                        }
                    }
                """.trimIndent(),
                ProgrammingLanguage.PYTHON to """
                    from typing import List

                    class Solution:
                        def twoSum(self, nums: List[int], target: int) -> List[int]:
                            # Write your solution here
                            pass
                """.trimIndent(),
                ProgrammingLanguage.KOTLIN to """
                    class Solution {
                        fun twoSum(nums: IntArray, target: Int): IntArray {
                            // Write your solution here
                            return intArrayOf()
                        }
                    }
                """.trimIndent()
            ),
            interviewHints = listOf(
                "Mention the O(n^2) brute-force approach first, then optimize to O(n).",
                "Store seen values and their indices in a Hash Map for O(1) complement lookup."
            )
        ),
        CodingProblem(
            id = "valid-parentheses",
            title = "2. Valid Parentheses",
            difficulty = Difficulty.EASY,
            category = "Stack",
            description = "Given a string s containing just the characters '(', ')', '{', '}', '[' and ']', determine if the input string is valid.\n\nOpen brackets must be closed by the same type of brackets in the correct LIFO order.",
            constraints = listOf(
                "1 <= s.length <= 10^4",
                "s consists of parentheses only '()[]{}'."
            ),
            examples = listOf(
                ProblemExample(input = "s = \"()[]{}\"", output = "true"),
                ProblemExample(input = "s = \"(]\"", output = "false")
            ),
            starterCode = mapOf(
                ProgrammingLanguage.CPP to """
                    #include <string>
                    #include <stack>
                    using namespace std;

                    class Solution {
                    public:
                        bool isValid(string s) {
                            // Write your solution here
                            return false;
                        }
                    };
                """.trimIndent(),
                ProgrammingLanguage.JAVA to """
                    import java.util.*;

                    class Solution {
                        public boolean isValid(String s) {
                            // Write your solution here
                            return false;
                        }
                    }
                """.trimIndent(),
                ProgrammingLanguage.PYTHON to """
                    class Solution:
                        def isValid(self, s: str) -> bool:
                            # Write your solution here
                            pass
                """.trimIndent(),
                ProgrammingLanguage.KOTLIN to """
                    class Solution {
                        fun isValid(s: String): Boolean {
                            // Write your solution here
                            return false
                        }
                    }
                """.trimIndent()
            ),
            interviewHints = listOf(
                "Explain why a Stack (LIFO) matches nested bracket structures.",
                "Check edge cases: closing bracket on an empty stack, or leftover open brackets at the end."
            )
        ),
        CodingProblem(
            id = "valid-palindrome",
            title = "3. Valid Palindrome (Two Pointers)",
            difficulty = Difficulty.EASY,
            category = "Two Pointers",
            description = "A phrase is a palindrome if, after converting all uppercase letters into lowercase letters and removing all non-alphanumeric characters, it reads the same forward and backward.\n\nGiven a string s, return true if it is a palindrome, or false otherwise.",
            constraints = listOf(
                "1 <= s.length <= 2 * 10^5",
                "s consists only of printable ASCII characters."
            ),
            examples = listOf(
                ProblemExample(
                    input = "s = \"A man, a plan, a canal: Panama\"",
                    output = "true",
                    explanation = "\"amanaplanacanalpanama\" is a palindrome."
                )
            ),
            starterCode = mapOf(
                ProgrammingLanguage.CPP to """
                    #include <string>
                    #include <cctype>
                    using namespace std;

                    class Solution {
                    public:
                        bool isPalindrome(string s) {
                            // Write your solution here
                            return false;
                        }
                    };
                """.trimIndent(),
                ProgrammingLanguage.JAVA to """
                    class Solution {
                        public boolean isPalindrome(String s) {
                            // Write your solution here
                            return false;
                        }
                    }
                """.trimIndent(),
                ProgrammingLanguage.PYTHON to """
                    class Solution:
                        def isPalindrome(self, s: str) -> bool:
                            # Write your solution here
                            pass
                """.trimIndent(),
                ProgrammingLanguage.KOTLIN to """
                    class Solution {
                        fun isPalindrome(s: String): Boolean {
                            // Write your solution here
                            return false
                        }
                    }
                """.trimIndent()
            ),
            interviewHints = listOf(
                "Compare O(n) extra space (filtering string) vs O(1) space using left and right pointers.",
                "Remember to skip non-alphanumeric characters inside the while loop."
            )
        ),
        CodingProblem(
            id = "longest-substring-no-repeat",
            title = "4. Longest Substring Without Repeating Characters",
            difficulty = Difficulty.MEDIUM,
            category = "Sliding Window",
            description = "Given a string s, find the length of the longest substring without duplicate characters.",
            constraints = listOf(
                "0 <= s.length <= 5 * 10^4",
                "s consists of English letters, digits, symbols and spaces."
            ),
            examples = listOf(
                ProblemExample(
                    input = "s = \"abcabcbb\"",
                    output = "3",
                    explanation = "The answer is \"abc\", with length 3."
                )
            ),
            starterCode = mapOf(
                ProgrammingLanguage.CPP to """
                    #include <string>
                    #include <unordered_set>
                    using namespace std;

                    class Solution {
                    public:
                        int lengthOfLongestSubstring(string s) {
                            // Write your solution here
                            return 0;
                        }
                    };
                """.trimIndent(),
                ProgrammingLanguage.JAVA to """
                    import java.util.*;

                    class Solution {
                        public int lengthOfLongestSubstring(String s) {
                            // Write your solution here
                            return 0;
                        }
                    }
                """.trimIndent(),
                ProgrammingLanguage.PYTHON to """
                    class Solution:
                        def lengthOfLongestSubstring(self, s: str) -> int:
                            # Write your solution here
                            pass
                """.trimIndent(),
                ProgrammingLanguage.KOTLIN to """
                    class Solution {
                        fun lengthOfLongestSubstring(s: String): Int {
                            // Write your solution here
                            return 0
                        }
                    }
                """.trimIndent()
            ),
            interviewHints = listOf(
                "Explain the Sliding Window technique with left and right pointers.",
                "Show how moving the left pointer maintains the invariant of unique characters in O(n) total time."
            )
        ),
        CodingProblem(
            id = "max-depth-binary-tree",
            title = "5. Maximum Depth of Binary Tree",
            difficulty = Difficulty.MEDIUM,
            category = "Trees & DFS/BFS",
            description = "Given the root of a binary tree, return its maximum depth.\n\nA binary tree's maximum depth is the number of nodes along the longest path from the root node down to the farthest leaf node.",
            constraints = listOf(
                "The number of nodes in the tree is in the range [0, 10^4].",
                "-100 <= Node.val <= 100"
            ),
            examples = listOf(
                ProblemExample(
                    input = "root = [3,9,20,null,null,15,7]",
                    output = "3"
                )
            ),
            starterCode = mapOf(
                ProgrammingLanguage.CPP to """
                    struct TreeNode {
                        int val;
                        TreeNode *left;
                        TreeNode *right;
                        TreeNode(int x) : val(x), left(nullptr), right(nullptr) {}
                    };

                    class Solution {
                    public:
                        int maxDepth(TreeNode* root) {
                            // Write your solution here
                            return 0;
                        }
                    };
                """.trimIndent(),
                ProgrammingLanguage.JAVA to """
                    class TreeNode {
                        int val;
                        TreeNode left;
                        TreeNode right;
                        TreeNode(int x) { val = x; }
                    }

                    class Solution {
                        public int maxDepth(TreeNode root) {
                            // Write your solution here
                            return 0;
                        }
                    }
                """.trimIndent(),
                ProgrammingLanguage.PYTHON to """
                    class Solution:
                        def maxDepth(self, root) -> int:
                            # Write your solution here
                            pass
                """.trimIndent(),
                ProgrammingLanguage.KOTLIN to """
                    class TreeNode(var `val`: Int) {
                        var left: TreeNode? = null
                        var right: TreeNode? = null
                    }

                    class Solution {
                        fun maxDepth(root: TreeNode?): Int {
                            // Write your solution here
                            return 0
                        }
                    }
                """.trimIndent()
            ),
            interviewHints = listOf(
                "Discuss both Recursive DFS and Iterative BFS (Level-Order Traversal).",
                "Clarify that recursion uses O(H) call stack space (O(N) worst case for skewed trees, O(log N) for balanced)."
            )
        ),
        CodingProblem(
            id = "merge-k-sorted-lists",
            title = "6. Merge K Sorted Arrays",
            difficulty = Difficulty.HARD,
            category = "Heap / Priority Queue",
            description = "You are given k sorted integer arrays. Merge all the arrays into one sorted array and return it.\n\nExplain both the naive concatenation approach and the optimal Min-Heap approach during your interview.",
            constraints = listOf(
                "k == arrays.length",
                "0 <= k <= 10^4",
                "Total elements N <= 10^5"
            ),
            examples = listOf(
                ProblemExample(
                    input = "arrays = [,,]",
                    output = ""
                )
            ),
            starterCode = mapOf(
                ProgrammingLanguage.CPP to """
                    #include <vector>
                    #include <queue>
                    using namespace std;

                    class Solution {
                    public:
                        vector<int> mergeKSorted(vector<vector<int>>& arrays) {
                            // Write your solution here
                            return {};
                        }
                    };
                """.trimIndent(),
                ProgrammingLanguage.JAVA to """
                    import java.util.*;

                    class Solution {
                        public List<Integer> mergeKSorted(int[][] arrays) {
                            // Write your solution here
                            return new ArrayList<>();
                        }
                    }
                """.trimIndent(),
                ProgrammingLanguage.PYTHON to """
                    import heapq
                    from typing import List

                    class Solution:
                        def mergeKSorted(self, arrays: List[List[int]]) -> List[int]:
                            # Write your solution here
                            pass
                """.trimIndent(),
                ProgrammingLanguage.KOTLIN to """
                    import java.util.PriorityQueue

                    class Solution {
                        fun mergeKSorted(arrays: List<IntArray>): List<Int> {
                            // Write your solution here
                            return emptyList()
                        }
                    }
                """.trimIndent()
            ),
            interviewHints = listOf(
                "Compare O(N log N) sorting all elements vs O(N log k) using a Min-Heap of size k.",
                "Clarify what happens if some inner arrays are empty."
            )
        )
    )
    val theoryArticles: List<TheoryArticle> = listOf(
        TheoryArticle(
            id = "interview-framework",
            title = "The UMPIRE Framework: How to Structure Every Coding Interview",
            category = "Communication & Strategy",
            readTimeMinutes = 4,
            summary = "Top tech candidates never jump straight into typing. Use the 6-step UMPIRE framework to communicate clearly and avoid hidden traps.",
            sections = listOf(
                TheorySection(
                    heading = "U - Understand & Clarify Edge Cases",
                    content = "Spend the first 2 minutes asking smart questions: Can the array be empty? Are numbers negative or duplicated? Is the input already sorted? This shows engineering maturity."
                ),
                TheorySection(
                    heading = "M & P - Match Pattern & Plan Before Coding",
                    content = "State a quick brute-force baseline first, then propose the optimal data structure (Hash Map, Two Pointers, Heap) and announce exact Time & Space Big-O BEFORE coding."
                ),
                TheorySection(
                    heading = "I, R, E - Implement, Review & Evaluate",
                    content = "Narrate your logic out loud while coding. Afterward, trace your code line-by-line with a small test case and an edge case instead of saying 'I am done'."
                )
            ),
            interviewTips = listOf(
                "Think out loud continuously — interviewers grade how you reason through trade-offs.",
                "Always state both Time Complexity and Auxiliary Space Complexity."
            )
        ),
        TheoryArticle(
            id = "big-o-cheatsheet",
            title = "Big-O Complexity & Constraint-to-Algorithm Cheat Sheet",
            category = "Algorithms & Complexity",
            readTimeMinutes = 5,
            summary = "Deduce the expected optimal time complexity directly from the problem's input size N in under 10 seconds.",
            sections = listOf(
                TheorySection(
                    heading = "Reading Constraints Like a Competitive Programmer",
                    content = "• N <= 20: O(2^N) or O(N!) -> Backtracking / Subsets\n• N <= 500: O(N^3) -> Floyd-Warshall / 3D DP\n• N <= 5,000: O(N^2) -> Nested Loops / 2D DP\n• N <= 10^5: O(N log N) or O(N) -> Sorting, Heap, Two Pointers, Hash Map\n• N <= 10^9: O(log N) or O(1) -> Binary Search / Math"
                ),
                TheorySection(
                    heading = "Common Space Complexity Traps",
                    content = "Recursion isn't O(1) space! A recursive DFS on a tree of height H uses O(H) call stack memory (which becomes O(N) in the worst case for a skewed tree)."
                )
            ),
            interviewTips = listOf(
                "Clarify worst-case vs amortized O(1) for Hash Maps and dynamic arrays.",
                "Mention if modifying the input array in-place saves O(N) extra space."
            )
        ),
        TheoryArticle(
            id = "data-structures-guide",
            title = "Choosing the Right Data Structure Under Pressure",
            category = "Data Structures",
            readTimeMinutes = 4,
            summary = "A rapid decision matrix for selecting Hash Maps, Stacks, Queues, Heaps, or Trees during live interviews.",
            sections = listOf(
                TheorySection(
                    heading = "Fast Lookup & Frequency Counting -> Hash Map / Set",
                    content = "Whenever you hear 'find pair', 'check duplicates', or 'count occurrences', reach for a Hash Map (unordered_map in C++, HashMap in Java/Kotlin, dict in Python) for O(1) average lookup."
                ),
                TheorySection(
                    heading = "Top-K Elements & Dynamic Minimum -> Min-Heap / Max-Heap",
                    content = "Whenever you need the smallest or largest K elements dynamically without re-sorting the entire dataset, use a PriorityQueue (Heap) for O(log K) insertions."
                )
            ),
            interviewTips = listOf(
                "Know the standard library names in your chosen language (e.g., PriorityQueue, ArrayDeque, unordered_map).",
                "Explain WHY you chose a data structure over alternatives."
            )
        ),
        TheoryArticle(
            id = "behavioral-tips",
            title = "Acing Technical Follow-Ups & Behavioral Questions (STAR)",
            category = "Soft Skills & Career",
            readTimeMinutes = 3,
            summary = "How to answer 'Tell me about a difficult bug' or 'How would you scale this?' with confidence.",
            sections = listOf(
                TheorySection(
                    heading = "The STAR Method (Situation, Task, Action, Result)",
                    content = "Keep stories under 2 minutes. Focus 60% of your answer on the specific technical Actions YOU took and quantify the Result (e.g., reduced latency by 40%)."
                ),
                TheorySection(
                    heading = "Handling 'What if the data doesn't fit in RAM?'",
                    content = "Mention external merge sort, streaming chunks, distributed hash partitioning, or database indexing — interviewers love practical systems awareness."
                )
            ),
            interviewTips = listOf(
                "Admit gracefully when you don't know something, then reason from first principles.",
                "Prepare 2–3 thoughtful questions to ask your interviewer at the end."
            )
        )
    )

    val initialPortfolio: List<PortfolioSubmission> = listOf(
        PortfolioSubmission(
            id = "demo-1",
            candidateName = "Alex Popescu",
            problemId = "two-sum",
            problemTitle = "1. Two Sum",
            difficulty = Difficulty.EASY,
            language = ProgrammingLanguage.KOTLIN,
            submittedCode = """
                class Solution {
                    fun twoSum(nums: IntArray, target: Int): IntArray {
                        val indexMap = HashMap<Int, Int>()
                        for (i in nums.indices) {
                            val complement = target - nums[i]
                            if (indexMap.containsKey(complement)) {
                                return intArrayOf(indexMap[complement]!!, i)
                            }
                            indexMap[nums[i]] = i
                        }
                        return intArrayOf()
                    }
                }
            """.trimIndent(),
            spokenExplanation = "I clarified that only one valid pair exists and indices cannot be reused. Instead of O(n^2) nested loops, I used a HashMap to store seen elements and lookup target - nums[i] in O(1) average time, achieving O(n) time and O(n) space.",
            evaluation = AiEvaluationResult(
                overallScore = 96,
                codeCorrectnessSummary = "Optimal single-pass HashMap implementation in idiomatic Kotlin. Clean variable naming and handles constraints accurately.",
                timeComplexity = "O(n)",
                spaceComplexity = "O(n)",
                communicationFeedback = "Structured explanation following the UMPIRE method: clarified constraints, contrasted brute-force vs optimal, and stated exact Big-O.",
                improvements = listOf("Consider mentioning integer overflow edge cases if target/nums are near Int.MAX_VALUE."),
                flashcards = listOf(
                    Flashcard("p1", "Why is single-pass HashMap O(n) time?", "Each lookup and insertion takes O(1) amortized time across n elements.", "Hash Map")
                )
            )
        ),
        PortfolioSubmission(
            id = "demo-2",
            candidateName = "Alex Popescu",
            problemId = "valid-parentheses",
            problemTitle = "2. Valid Parentheses",
            difficulty = Difficulty.EASY,
            language = ProgrammingLanguage.CPP,
            submittedCode = """
                #include <string>
                #include <stack>
                using namespace std;

                class Solution {
                public:
                    bool isValid(string s) {
                        stack<char> st;
                        for (char c : s) {
                            if (c == '(' || c == '{' || c == '[') {
                                st.push(c);
                            } else {
                                if (st.empty()) return false;
                                if (c == ')' && st.top() != '(') return false;
                                if (c == '}' && st.top() != '{') return false;
                                if (c == ']' && st.top() != '[') return false;
                                st.pop();
                            }
                        }
                        return st.empty();
                    }
                };
            """.trimIndent(),
            spokenExplanation = "Since brackets follow Last-In First-Out matching, I used std::stack. I handled edge cases where a closing bracket appears when the stack is empty, and checked st.empty() at the end. Time is O(n) and space is O(n).",
            evaluation = AiEvaluationResult(
                overallScore = 94,
                codeCorrectnessSummary = "Clean C++ stack solution covering all edge cases including unmatched opening and closing brackets.",
                timeComplexity = "O(n)",
                spaceComplexity = "O(n)",
                communicationFeedback = "Clear justification for choosing LIFO std::stack and explicit verification of edge cases.",
                improvements = listOf("An early odd-length check (s.size() % 2 != 0) can return false in O(1)."),
                flashcards = listOf(
                    Flashcard("p2", "What edge cases must be checked in Valid Parentheses?", "Empty stack on closing bracket, mismatched bracket types, and non-empty stack after loop.", "Stack")
                )
            )
        )
    )
    fun getProblemById(id: String): CodingProblem? = problems.find { it.id == id }
}