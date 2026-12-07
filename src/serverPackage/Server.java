package serverPackage;

import java.io.*;
import java.net.*;
import sharedPackage.Operation;

public class Server {
    public static void main(String[] args) {
        int port = 1234;
        System.out.println("=========================================================");
        System.out.println(" Serveur TCP - Échange d'Objets (Serializable)");
        System.out.println(" Port d'écoute : " + port);
        System.out.println("=========================================================");

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Serveur en attente de connexions...");

            while (true) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    System.out.println("\n[Client Connecté] : " + clientSocket.getRemoteSocketAddress());

                    // Toujours initialiser ObjectOutputStream avant ObjectInputStream
                    ObjectOutputStream out = new ObjectOutputStream(clientSocket.getOutputStream());
                    out.flush();
                    ObjectInputStream in = new ObjectInputStream(clientSocket.getInputStream());

                    while (true) {
                        try {
                            Object received = in.readObject();
                            if (received == null) break;

                            if (received instanceof Operation) {
                                Operation op = (Operation) received;
                                System.out.println("[Reçu Objet] " + op.getOperand1() + " " + op.getOperator() + " " + op.getOperand2());

                                try {
                                    double result = calculate(op);
                                    op.setResult(result);
                                    out.writeObject(op);
                                    out.flush();
                                    System.out.println("[Envoyé Objet Calculé] : " + op);
                                } catch (ArithmeticException | IllegalArgumentException e) {
                                    op.setError(e.getMessage());
                                    out.writeObject(op);
                                    out.flush();
                                    System.out.println("[Erreur envoyée] : " + e.getMessage());
                                }
                            }
                        } catch (EOFException | SocketException e) {
                            // Déconnexion normale du client
                            break;
                        }
                    }

                    clientSocket.close();
                    System.out.println("[Client Déconnecté]");

                } catch (ClassNotFoundException e) {
                    System.err.println("Classe d'objet inconnue reçue : " + e.getMessage());
                } catch (IOException e) {
                    System.err.println("Erreur session client : " + e.getMessage());
                }
            }

        } catch (IOException e) {
            System.err.println("Erreur Serveur : " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static double calculate(Operation op) {
        double num1 = op.getOperand1();
        double num2 = op.getOperand2();
        String operator = op.getOperator();

        switch (operator) {
            case "+":
                return num1 + num2;
            case "-":
                return num1 - num2;
            case "*":
                return num1 * num2;
            case "/":
                if (num2 == 0) {
                    throw new ArithmeticException("Division par zéro impossible !");
                }
                return num1 / num2;
            default:
                throw new IllegalArgumentException("Opérateur non supporté : " + operator);
        }
    }
}
