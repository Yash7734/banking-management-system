package com.bank.Java8Streams;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class AnagramString {
    // Approach 1 : Traditional Java Sorting
    // Time Complexity : O(n log n) & Space Complexity : O(n)
//    public static void main(String[] args) {
//        String str1 = "listen";
//        String str2 = "silent";
//        if (str1.length() != str2.length()) {
//            System.out.println("Not Anagrams");
//            return;
//        }
//
//        char[] arr1 = str1.toCharArray();
//        char[] arr2 = str2.toCharArray();
//        Arrays.sort(arr1);
//        Arrays.sort(arr2);
//        if (Arrays.equals(arr1,arr2)) {
//            System.out.println(("Anagrams"));
//        }
//        else {
//            System.out.println("Not Anagrams");
//        }
//    }

    // Approach 2 : Character Frequency Array
    // Time Complexity : O(n) & Space Complexity : O(1)
//    public static void main(String[] args) {
//        String str1 = "listen";
//        String str2 = "silent";
//        if (str1.length() != str2.length()) {
//            System.out.println("Not Anagrams");
//            return;
//        }
//        int[] frequency = new int[26];
//        for (int i=0; i< str1.length(); i++) {
//            frequency[str1.charAt(i) - 'a']++;
//            frequency[str2.charAt(i) - 'a']--;
//        }
//        boolean isAnagram = true;
//        for (int count : frequency) {
//            if (count != 0) {
//                isAnagram = false;
//                break;
//            }
//        }
//        System.out.println(isAnagram ? "Anagram" : "Not Anagram");
//    }

    // Approach 3 : Java 8 Streams with groupingBy
    // Time Complexity : O(n) & Space Complexity : O(k) where K is number of distinct characters
//    public static void main(String[] args) {
//        String str1 = "listen";
//        String str2 = "silent";
//        Map<Character, Long> map1 = str1.chars()
//                .mapToObj(c -> (char) c)
//                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
//        Map<Character, Long> map2 = str2.chars()
//                .mapToObj(c -> (char) c)
//                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
//        System.out.println(map1.equals(map2) ? "Anagram" : "Not Anagrams");
//    }

    // Approach 4 : Java 8 Streams with sorting
    // Time Complexity : O(n log n) & Space Complexity : O(n)
    public static void main(String[] args) {
        String str1 = "listen";
        String str2 = "silent";
        String sorted1 = str1.chars().sorted()
                        .mapToObj(c -> String.valueOf((char) c)).collect(Collectors.joining());
        String sorted2 = str2.chars().sorted()
                        .mapToObj(c -> String.valueOf((char) c)).collect(Collectors.joining());
        System.out.println(sorted1.equals(sorted2) ? "Anagram" : "Not Anagrams");
    }

}
