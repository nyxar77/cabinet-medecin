package com.cabinet.config;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class TextStorageEngine {

    private static final String FILE_PATH = "data/data_initiale.txt";

    public static List<String> lireToutesLesLignes() {
        List<String> lignes = new ArrayList<>();
        File fichier = new File(FILE_PATH);

        if (!fichier.exists()) {
            return lignes;
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(fichier), StandardCharsets.UTF_8))) {
            String ligne;
            while ((ligne = reader.readLine()) != null) {
                lignes.add(ligne);
            }
        } catch (IOException e) {
            System.err.println("Erreur de lecture du fichier TXT: " + e.getMessage());
        }
        return lignes;
    }

    public static void ecrireLignes(List<String> nouvellesLignes) {
        File fichier = new File(FILE_PATH);
        File dossier = fichier.getParentFile();
        if (dossier != null && !dossier.exists()) {
            dossier.mkdirs();
        }

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(fichier, false), StandardCharsets.UTF_8))) {
            for (String ligne : nouvellesLignes) {
                writer.write(ligne);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Erreur d'écriture dans le fichier TXT: " + e.getMessage());
        }
    }
}