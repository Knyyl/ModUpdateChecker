package top.knyyl.ModManager;

import com.google.gson.Gson;

import java.io.*;
import java.util.Arrays;
import java.util.Stack;

public class Main {
    Gson gson = new Gson();

    public void write(String filename, String[] mods, String path) throws IOException {
        String modsJson = gson.toJson(mods);
        System.out.println(modsJson);
        try (BufferedWriter outputWriter = new BufferedWriter(new FileWriter(path + File.separator + filename))) {
            outputWriter.write(modsJson);
        }
    }

    public String[] read(String path) {
        try (FileReader reader = new FileReader(path + File.separator + "Servermods.json")) {
            String[] modsOnServer = gson.fromJson(reader, String[].class);
            System.out.println(Arrays.toString(modsOnServer));
            return modsOnServer;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new String[0];
    }

    public static void main(String[] args) throws IOException {
        Main main = new Main();
        String modsLocation = System.getProperty("user.dir");
        BufferedReader r = new BufferedReader(new InputStreamReader(System.in));
        System.out.println("Please specify mods folder location. Press Enter to use current directory");
        String s = r.readLine();
        if (!s.isEmpty()) {
            modsLocation = s;
        }

        File dir = new File(modsLocation);
        File[] files = dir.listFiles();
        if (files == null) {
            System.out.println("Directory not found or empty.");
            return;
        }

        String[] filesstr = new String[files.length];
        for (int i = 0; i < files.length; i++) {
            filesstr[i] = files[i].getName();
        }

        Arrays.sort(filesstr);
        System.out.println("Local files in alphabetical order:");
        for (String f : filesstr) {
            System.out.println(f);
        }

        main.write("mods.json", filesstr, modsLocation);

        String[] modslist = main.read(modsLocation);
        Arrays.sort(modslist);


        Arrays.sort(filesstr);
        Arrays.sort(modslist);

        System.out.println("Local files (sorted): " + Arrays.toString(filesstr));
        System.out.println("Server mods (sorted): " + Arrays.toString(modslist));

        int i = 0, j = 0;
        System.out.println("\nDifferences found:");
        while (i < filesstr.length && j < modslist.length) {
            int cmp = filesstr[i].compareTo(modslist[j]);
            if (cmp == 0) {

                i++;
                j++;
            } else if (cmp < 0) {
                System.out.println("Extra locally: " + filesstr[i]);
                i++;
            } else {
                System.out.println("Missing locally: " + modslist[j]);
                j++;
            }
        }
        while (i < filesstr.length) {
            System.out.println("Extra locally: " + filesstr[i]);
            i++;
        }
        while (j < modslist.length) {
            System.out.println("Missing locally: " + modslist[j]);
            j++;
        }
    }
}