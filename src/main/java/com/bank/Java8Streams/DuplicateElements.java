package com.bank.Java8Streams;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class DuplicateElements {
    public static void main(String[] args) {
        List<Integer> list = Arrays.asList(1,1,2,3,3,4,4,5,6,6,7,8,9,10);
        Set<Integer> seen = new HashSet<>();
        Set<Integer> duplicateElements = list.stream().filter(n -> !seen.add(n)).collect(Collectors.toSet());
        System.out.println(duplicateElements);
    }
}
