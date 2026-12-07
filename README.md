# TP 2 : Les sockets en mode connecté TCP : E/R de CC & objets
## Activité 2-2 : Échange des objets entre Client/Serveur via les Sockets TCP

**Faculté des Sciences de Sfax (FSS)**  
**Département d'Informatique et des Communications**  
**Filière :** Auditoire LSI 3 — Année Universitaire 2026 – 2027  
**Matière :** Développement d'applications réparties  
**Enseignantes :** Corinne Amel ZAYANI / Amal ABID / Zeineb DAOUD  

---

## 1. Objectifs de l'activité
- Implémenter l'échange d'objets Java complets entre un client et un serveur via les sockets TCP.
- Utiliser l'interface standard `java.io.Serializable` pour permettre la sérialisation et la transmission réseau d'objets métiers.
- Manipuler les flux d'objets `ObjectOutputStream` et `ObjectInputStream`.
- Transmettre un objet contenant les opérandes et l'opérateur, calculer le résultat côté serveur, et renvoyer l'objet calculé au client.

---

## 2. Structure du Projet

```
TP2_Activite2_2/
├── .gitignore
├── README.md
├── TP2_Activite2_2.iml
└── src/
    ├── sharedPackage/
    │   └── Operation.java         # Modèle métier sérialisable (operand1, operand2, operator, result, error)
    ├── clientPackage/
    │   └── Client.java            # Client instanciant, envoyant et recevant des objets Operation
    └── serverPackage/
        └── Server.java            # Serveur désérialisant l'objet, effectuant le calcul et renvoyant le résultat
```

---

## 3. Détails d'Implémentation

### 1. La classe `Operation` (`Serializable`)
```java
public class Operation implements Serializable {
    private static final long serialVersionUID = 1L;
    private double operand1;
    private double operand2;
    private String operator;
    private double result;
    private String error;
    // Constructeur, getters, setters, toString()
}
```
L'interface marqueur `Serializable` indique à la machine virtuelle Java (JVM) que l'état de l'objet peut être converti en un flux continu d'octets (*marshaling*) et reconstruit à l'arrivée (*unmarshaling*).

### 2. Flux `ObjectOutputStream` et `ObjectInputStream`
- `ObjectOutputStream` écrit l'en-tête de sérialisation (*Stream Header*). Il est recommandé de créer le flux de sortie en premier et d'appeler `out.flush()` pour éviter les interblocages (*deadlocks*) à l'initialisation de la connexion.

---

## 4. Compilation et Exécution

### Compilation via Terminal :
```bash
javac -d out/production/TP2_Activite2_2 src/sharedPackage/*.java src/clientPackage/*.java src/serverPackage/*.java
```

### Démarrage du Serveur :
```bash
java -cp out/production/TP2_Activite2_2 serverPackage.Server
```

### Lancement du Client :
Dans un second terminal :
```bash
java -cp out/production/TP2_Activite2_2 clientPackage.Client
```

---

## 5. Traces d'Exécution

### Console Client :
```text
=========================================================
 Client TCP - Calculatrice par Échange d'Objets
=========================================================
Tentative de connexion au serveur (localhost:1234)...
Connecté avec succès au serveur !

Entrez une opération (ex: 55 * 25) ou 'quit' pour quitter : 55 * 25
Envoi de l'objet Operation : 55.0 * 25.0
[Réponse Serveur - Succès] : 55.0 * 25.0 = 1375.0

Entrez une opération (ex: 55 * 25) ou 'quit' pour quitter : 15 / 0
Envoi de l'objet Operation : 15.0 / 0.0
[Réponse Serveur - Erreur] : Division par zéro impossible !

Entrez une opération (ex: 55 * 25) ou 'quit' pour quitter : quit

Déconnexion du client. Au revoir !
```

### Console Serveur :
```text
=========================================================
 Serveur TCP - Échange d'Objets (Serializable)
 Port d'écoute : 1234
=========================================================
Serveur en attente de connexions...

[Client Connecté] : /127.0.0.1:59012
[Reçu Objet] 55.0 * 25.0
[Envoyé Objet Calculé] : 55.0 * 25.0 = 1375.0
[Reçu Objet] 15.0 / 0.0
[Erreur envoyée] : Division par zéro impossible !
[Client Déconnecté]
```
