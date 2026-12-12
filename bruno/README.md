# CamerQuiz API - Collection Bruno

Cette collection Bruno contient l'ensemble des requêtes permettant de tester les endpoints de l'API backend **CamerQuiz**.

## 🚀 Structure de la collection

```
bruno/
├── bruno.json                      # Configuration de la collection
├── environments/
│   ├── Local.bru                   # Variables d'environnement Local (http://localhost:8086)
│   └── Production.bru              # Variables d'environnement Production
├── 01 - Auth/                      # Endpoints d'authentification
│   ├── 01 - Spring Security Form Login.bru
│   ├── 02 - Spring Security Logout.bru
│   └── 03 - JWT Login (Prévue API).bru
├── 02 - Users/                     # Gestion des utilisateurs
│   ├── 01 - Create User.bru        (sauvegarde automatique de `userId`)
│   ├── 02 - Get All Users.bru
│   ├── 03 - Get User By ID.bru
│   ├── 04 - Search Users By Token.bru
│   ├── 05 - Update User.bru
│   ├── 06 - Get User Score.bru
│   ├── 07 - Get User Gains History.bru
│   ├── 08 - Get User Parties.bru
│   └── 09 - Delete User.bru
├── 03 - Categories/                # Gestion des catégories de quiz
│   ├── 01 - Create Category.bru    (sauvegarde automatique de `categoryId`)
│   ├── 02 - Get Category By ID.bru
│   ├── 03 - Search Category By Name.bru
│   ├── 04 - Update Category.bru
│   ├── 05 - Get Questions By Category.bru
│   └── 06 - Delete Category.bru
└── 04 - Parties/                   # Gestion des parties de jeu
    ├── 01 - Create Party.bru       (sauvegarde automatique de `partyCode`)
    ├── 02 - Get All Parties.bru
    ├── 03 - Get Party By Code.bru
    ├── 04 - Update Party.bru
    ├── 05 - Get Quizzes By Party.bru
    ├── 06 - Get Users In Party.bru
    └── 07 - Delete Party.bru
```

## ⚙️ Variables d'environnement configurées (`Local`)

| Variable | Valeur par défaut | Description |
|---|---|---|
| `baseUrl` | `http://localhost:8086` | Port configuré dans `application.properties` |
| `userId` | Dynamique | Alimenté automatiquement par la réponse de `Create User` |
| `categoryId` | `1` (ou dynamique) | Alimenté automatiquement par la réponse de `Create Category` |
| `partyCode` | Dynamique | Alimenté automatiquement par la réponse de `Create Party` |
| `authToken` | Dynamique | Token JWT si authentification par token |

## 📖 Comment ouvrir la collection dans Bruno

1. Lancez **Bruno**.
2. Dans le menu ou la page d'accueil, cliquez sur **"Open Collection"**.
3. Sélectionnez le dossier : `c:\Users\NIkk\IdeaProjects\camerquiz\bruno`.
4. Sélectionnez l'environnement **Local** en haut à droite de Bruno.
5. Démarrez votre serveur Spring Boot (`server.port=8086`).
6. Vous êtes prêt à tester !
