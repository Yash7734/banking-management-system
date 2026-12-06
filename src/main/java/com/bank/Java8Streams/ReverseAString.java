package com.bank.Java8Streams;

import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class ReverseAString {
    // Approach 1 : Traditional Java - For Loop
    // Time Complexity : O(n^2)
    // Space Complexity : O(n^2)
//    public static void main(String[] args) {
//        String input = "Java Programming";
//        String reversed = "";
//        for (int i= input.length()-1; i >= 0; i--) {
//            reversed = reversed + input.charAt(i);
//        }
//        System.out.println(reversed);
//    }

    // Approach 2 : StringBuilder - reverse()
    // Time Complexity : O(n)
    // Space Complexity : O(n)
//    public static void main(String[] args) {
//        String input = "Java Programming";
//        StringBuilder sb = new StringBuilder(input);
//        String reversed = sb.reverse().toString();
//        System.out.println(reversed);
//    }

    // Approach 3 : Java 8 Streams - IntStream
    // Time and Space Complexity : O(n) and O(n)
//    public static void main(String[] args) {
//        String input = "Java Programming";
//        String reversed = IntStream.range(0, input.length())
//                .mapToObj(i -> input.charAt(input.length() -1 - i))
//                .map(String::valueOf)
//                .collect(Collectors.joining());
//        System.out.println(reversed);
//    }

    // Approach 4 : Character Array - Two Pointers
    // Time and Space Complexity : O(n) and O(n)
    public static void main(String[] args) {
        String input = "Java Programming";
        char[] arr = input.toCharArray();
        int left = 0;
        int right = arr.length - 1;
        while (left < right) {
            char temp = arr[left];
            arr[left] = arr[right];
            arr[right] = temp;
            left++;
            right--;
        }
        String reversed = new String(arr);
        System.out.println(reversed);
    }
}
