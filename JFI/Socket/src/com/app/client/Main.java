package com.app.client;

import com.app.protocol.ProtocolUtils.Response;

public class Main {
    public static void main(String[] args) throws Exception {
        SocketClient client = new SocketClient("localhost", 5555);
        client.connect();

        // Calculator
        Response r1 = client.send(
                "com.app.business.Calculator",
                "add",
                new Object[] { 7, 5 },
                new String[] { "int", "int" });
        if (r1.error == null) {
            System.out.println("7 + 5 = " + r1.result);
        } else {
            System.err.println("ERROR: " + r1.error);
        }
        Response r2 = client.send(
                "com.app.business.Calculator",
                "subtract",
                new Object[] { 10, 3 },
                new String[] { "int", "int" });
        if (r2.error == null) {
            System.out.println("10 - 3 = " + r2.result);
        } else {
            System.err.println("ERROR: " + r2.error);
        }
        Response r3 = client.send(
                "com.app.business.Calculator",
                "multiply",
                new Object[] { 4, 6 },
                new String[] { "int", "int" });
        if (r3.error == null) {
            System.out.println("4 * 6 = " + r3.result);
        } else {
            System.err.println("ERROR: " + r3.error);
        }
        Response r4 = client.send(
                "com.app.business.Calculator",
                "divide",
                new Object[] { 20, 4 },
                new String[] { "int", "int" });
        if (r4.error == null) {
            System.out.println("20 / 4 = " + r4.result);
        } else {
            System.err.println("ERROR: " + r4.error);
        }

        // StringManager
        Response r5 = client.send(
                "com.app.business.StringManager",
                "repeat",
                new Object[] { "Hello", 3 },
                new String[] { "java.lang.String", "int" });
        System.out.println("Repeat Hello x3: " + (r5.error == null ? r5.result : "ERR"));

        Response r6 = client.send(
                "com.app.business.StringManager",
                "reverse",
                new Object[] { "Hello" },
                new String[] { "java.lang.String" });
        if (r6.error == null) {
            System.out.println("Reverse Hello: " + r6.result);
        } else {
            System.err.println("ERROR: " + r6.error);
        }

        Response r7 = client.send(
                "com.app.business.StringManager",
                "length",
                new Object[] { "Hello" },
                new String[] { "java.lang.String" });
        if (r7.error == null) {
            System.out.println("Length of Hello: " + r7.result);
        } else {
            System.err.println("ERROR: " + r7.error);
        }

        // DateUtil
        Response r8 = client.send(
                "com.app.business.DateUtil",
                "today",
                new Object[] {},
                new String[] {});
        if (r8.error == null) {
            System.out.println("Current Date: " + r8.result);
        } else {
            System.err.println("ERROR: " + r8.error);
        }
        Response r9 = client.send(
                "com.app.business.DateUtil",
                "formatDate",
                new Object[] { 2025, 7, 22 },
                new String[] { "int", "int", "int" });
        if (r9.error == null) {
            System.out.println("Formatted Date: " + r9.result);
        } else {
            System.err.println("ERROR: " + r9.error);
        }
        Response r10 = client.send(
                "com.app.business.DateUtil",
                "daysBetween",
                new Object[] { 2025, 7, 1, 2025, 7, 15 },
                new String[] { "int", "int", "int", "int", "int", "int" });
        if (r10.error == null) {
            System.out.println("Days Between: " + r10.result);
        } else {
            System.err.println("ERROR: " + r10.error);
        }

        // Close the client connection
        client.close();
    }
}