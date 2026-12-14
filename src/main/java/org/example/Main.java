package org.example;

public class Main {
    public static void main(String[] args) {
        System.out.println("task2");
        System.out.println(Lab8Tasks.alphabetPositions("Привет, Мир!"));

        System.out.println("\ntask16");
        String poem = "Море моет маленький мыс, мрак миновал.";
        System.out.println(Lab8Tasks.commonLetters(poem));

        System.out.println("\ntask2(C)");
        System.out.println(Lab8Tasks.encrypt("abcdefghijklmnop"));
    }
}