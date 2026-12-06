package com.bank.Java8Streams;

import java.util.stream.IntStream;

public class StringIsPalindrome {
//    // Approach 1 : Traditional Java (For Loop)
//    // Time Complexity : O(n^2)
//    // Space Complexity : O(n^2)
//    public static void main(String[] args) {
//        String input = "MADAM";
//        String reversed = "";
//        for (int i=input.length()-1;i>=0;i--){
//            reversed = reversed +input.charAt(i);
//        }
//        if (input.equals(reversed)) {
//            System.out.println("Palindrome");
//        }
//        else {
//            System.out.println("Not Palindrome");
//        }
//    }

    // Approach 2 : StringBuilder
    // Time Complexity : O(n)
    // Space Complexity : O(n)
//    public static void main(String[] args) {
//        String input = "MADAM";
//        String reversed = new StringBuilder(input).reverse().toString();;
//        if (input.equals(reversed)) {
//            System.out.println("Palindrome");
//        }
//        else {
//            System.out.println("Not Palindrome");
//        }
//    }

    // Approach 3 : Java 8 Streams
    // Time Complexity : O(n)
    // Space Complexity : O(1)
//    public static void main(String[] args) {
//        String input = "MADAM";
//        boolean result = IntStream.range(0, input.length()/2)
//                .allMatch(i -> input.charAt(i) == input.charAt(input.length() -1 - i));
//        System.out.println(result ? "Palindrome" : "Not Palindrome");
//    }

    // Approach 3 : Java 8 Streams
    // Time Complexity : O(n)
    // Space Complexity : O(1)
    public static void main(String[] args) {
        String input = "MADAM";
        int left = 0;
        int right = input.length() - 1;
        boolean isPalindrome = true;
        while (left < right) {
            if (input.charAt(left) != input.charAt(right)) {
                isPalindrome = false;
                break;
            }
            left++;
            right--;
        }
        System.out.println(isPalindrome ? "Palindrome" : "Not Palindrome");
    }


}
