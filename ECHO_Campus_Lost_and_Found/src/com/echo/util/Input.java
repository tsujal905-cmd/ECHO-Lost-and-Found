package com.echo.util;

import java.util.Scanner;

public final class Input {
    private Input() {}
    public static String readLine(Scanner sc, String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }
    public static int readInt(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = sc.nextLine().trim();
            try { return Integer.parseInt(value); }
            catch (NumberFormatException e) { System.out.println("Please enter a valid number."); }
        }
    }
}
