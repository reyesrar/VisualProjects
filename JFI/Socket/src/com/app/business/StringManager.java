package com.app.business;

public class StringManager {
    public String repeat(String s, int times) {
        return s.repeat(times);
    }

    public String reverse(String s) {
        return new StringBuilder(s).reverse().toString();
    }

    public int length(String s) {
        return s.length();
    }
}