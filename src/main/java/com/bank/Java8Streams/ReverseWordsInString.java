package com.bank.Java8Streams;

import java.util.Arrays;
import java.util.Collections;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class ReverseWordsInString {
    // Approach 1 : Traditional Java
    // Time Complexity : O(n)
    // Space Complexity : O(n)
//    public static void main(String[] args) {
//        String input = "Java is a powerful language";
//        String[] words = input.split(" ");
//        StringBuilder result = new StringBuilder();
//        for (int i = words.length-1;i>=0;i--) {
//            result.append(words[i]);
//            if (i != 0) {
//                result.append(" ");
//            }
//        }
//        System.out.println(result);
//    }

    // Approach 2 : StringBuilder
    // Time Complexity : O(n)
    // Space Complexity : O(n)
//    public static void main(String[] args) {
//        String input = "Java is a powerful language";
//        String[] words = input.split(" ");
//        StringBuilder result = new StringBuilder();
//        for (int i = words.length - 1; i >= 0; i--) {
//            result.append(words[i]).append(" ");
//        }
//        System.out.println(result.toString().trim());
//    }

    // Approach 3 : Java8 Streams
//    public static void main(String[] args) {
//        String input = "Java is a powerful language";
//        String result = Arrays.stream(input.split(" "))
//                .collect(Collectors.collectingAndThen(Collectors.toList(),
//                        list -> { Collections.reverse(list);
//                return String.join(" ", list);
//                }
//                ));
//        System.out.println(result);
//    }
//    public static void main(String[] args) {
//        String input = "Java is a powerful language";
//        String[] words = input.split(" ");
//        String result = IntStream.range(0, words.length)
//                .mapToObj(i -> words[words.length -1 - i])
//                .collect(Collectors.joining(" "));
//        System.out.println(result);
//    }

    // Approach 4 : Two Pointers
    // Time Complexity : O(n)
    // Space Complexity : O(n)
    public static void main(String[] args) {
        String input = "Java is a powerful language";
        char[] arr = input.toCharArray();
        reverse(arr, 0, arr.length - 1);
        int start = 0;
        for (int i=0;i<=arr.length;i++) {
            if (i == arr.length || arr[i] == ' ') {
                reverse(arr, start, i - 1);
                start = i + 1;
            }
        }
        System.out.println(new String(arr));
    }

    private static void reverse(char[] arr, int left, int right) {
        while (left < right) {
            char temp = arr[left];
            arr[left] = arr[right];
            arr[right] = temp;
            left++;
            right--;
        }
    }
}
