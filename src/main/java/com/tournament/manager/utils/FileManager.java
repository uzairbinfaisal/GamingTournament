package com.tournament.manager.utils;

import java.io.*;

public class FileManager {

    public static void saveObject(
            Object object,
            String fileName) throws IOException {

        ObjectOutputStream output =
                new ObjectOutputStream(
                        new FileOutputStream(fileName));

        output.writeObject(object);

        output.close();
    }

    public static Object loadObject(
            String fileName)
            throws IOException, ClassNotFoundException {

        ObjectInputStream input =
                new ObjectInputStream(
                        new FileInputStream(fileName));

        Object obj = input.readObject();

        input.close();

        return obj;
    }
}