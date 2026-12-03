package com.example.Task1;

import java.lang.reflect.Field;
import java.util.Scanner;

public class Reflection {

    void main() throws Exception {
        Scanner scanner = new Scanner(System.in);

        String literalStr = "Initial";
        IO.println("Before modification: " + literalStr);
        mutateString(literalStr, "Hacked");
        IO.println("After modification: " + literalStr + "\n");

        IO.println("Enter initial string: ");
        String inputStr = scanner.nextLine();
        IO.println("Before modification: " + inputStr);
        IO.println("Enter replacement value: ");
        String replacement = scanner.nextLine();
        mutateString(inputStr, replacement);
        IO.println("After modification: " + inputStr);
    }

    private static void mutateString(String target, String newValue) throws Exception {
        Field valueField = String.class.getDeclaredField("value");
        valueField.setAccessible(true);

        byte[] newBytes = (byte[]) valueField.get(newValue);
        valueField.set(target, newBytes);
    }
}