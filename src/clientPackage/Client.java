package clientPackage;

import java.io.*;
import java.net.*;
import java.util.Scanner;
import sharedPackage.Operation;

public class Client {
    public static void main(String[] args) {
        String host = "localhost";
        int port = 1234;

        if (args.length >= 1) {
            host = args[0];
        }
        if (args.length >= 2) {
            port = Integer.parseInt(args[1]);
        }

        Socket socket = null;
        Scanner scanner = new Scanner(System.in);

        System.out.println("=========================================================");
        System.out.println(" Client TCP - Calculatrice par Échange d'Objets");
        System.out.println("=========================================================");

        try {
            System.out.println("Tentative de connexion au serveur (" + host + ":" + port + ")...");
            socket = new Socket(host, port);
            System.out.println("Connecté avec succès au serveur !");

            // Toujours initialiser ObjectOutputStream avant ObjectInputStream
            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

            while (true) {
                System.out.print("\nEntrez une opération (ex: 55 * 25) ou 'quit' pour quitter : ");
                if (!scanner.hasNextLine()) break;
                String input = scanner.nextLine().trim();

                if (input.equalsIgnoreCase("quit") || input.equalsIgnoreCase("exit")) {
                    break;
                }

                if (isValidInput(input)) {
                    String[] parts = input.replaceAll("\\s+", " ").split(" ");
                    double num1 = Double.parseDouble(parts[0]);
                    String operator = parts[1];
                    double num2 = Double.parseDouble(parts[2]);

                    // Création de l'objet métier Serializable
                    Operation operation = new Operation(num1, num2, operator);
                    System.out.println("Envoi de l'objet Operation : " + operation.getOperand1() + " " + operation.getOperator() + " " + operation.getOperand2());

                    // Émission de l'objet sur le réseau
                    out.writeObject(operation);
                    out.flush();

                    // Réception de la réponse sous forme d'objet
                    Object response = in.readObject();
                    if (response instanceof Operation) {
                        Operation opResult = (Operation) response;
                        if (opResult.getError() != null) {
                            System.out.println("[Réponse Serveur - Erreur] : " + opResult.getError());
                        } else {
                            System.out.println("[Réponse Serveur - Succès] : " + opResult.getOperand1() + " " + opResult.getOperator() + " " + opResult.getOperand2() + " = " + opResult.getResult());
                        }
                    } else {
                        System.out.println("[Réponse Serveur] : " + response);
                    }
                } else {
                    System.out.println("[Validation Client Refusée] Syntaxe invalide !");
                    System.out.println(" -> Format attendu : <nombre> <opérateur> <nombre>");
                    System.out.println(" -> Exemple valide : 55 * 25");
                }
            }

            System.out.println("\nDéconnexion du client. Au revoir !");

        } catch (Exception e) {
            System.err.println("Erreur client : " + e.getMessage());
        } finally {
            try {
                if (socket != null) socket.close();
                scanner.close();
            } catch (IOException e) {
                System.err.println("Erreur fermeture socket : " + e.getMessage());
            }
        }
    }

    private static boolean isValidInput(String input) {
        input = input.trim().replaceAll("\\s+", " ");
        String[] parts = input.split(" ");

        if (parts.length != 3) return false;

        try {
            Double.parseDouble(parts[0]);
            Double.parseDouble(parts[2]);
        } catch (NumberFormatException e) {
            return false;
        }

        String operator = parts[1];
        return operator.equals("+") || operator.equals("-") || operator.equals("*") || operator.equals("/");
    }
}
