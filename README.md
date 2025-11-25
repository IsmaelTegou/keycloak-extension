# Keycloak Login Notification Demo

## 📋 Description
Projet de démonstration d'un système de notification automatique lors de connexion utilisateur via Keycloak 26.x.

Lorsqu'un utilisateur se connecte, un événement est intercepté par Keycloak et une notification est automatiquement envoyée avec les informations suivantes :
- 👤 Nom et prénom de l'utilisateur
- 📱 Type d'appareil utilisé (iPhone, Android, PC, etc.)
- 📍 Localisation approximative (basée sur l'IP)
- ⏰ Date et heure de connexion

## 🏗️ Architecture

```
┌─────────────┐         ┌──────────────┐         ┌─────────────────┐
│  Utilisateur│────────>│  Keycloak    │────────>│  API            │
│             │  Login  │  + Listener  │  HTTP   │  Notification   │
└─────────────┘         └──────────────┘         └─────────────────┘
                              │
                              ├─> Détection appareil
                              ├─> Géolocalisation IP
                              └─> Construction payload
```

## 📁 Structure du projet

```
keycloak-login-notification-demo/
├── docker-compose.yml                          # Configuration Docker
├── keycloak-event-listener/                    # Extension SPI Keycloak
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/java/cm/keypay/keycloak/
│       ├── LoginNotificationEventListenerProvider.java
│       ├── LoginNotificationEventListenerProviderFactory.java
│       ├── dto/
│       │   ├── NotificationRequest.java
│       │   └── Recipient.java
│       └── utils/
│           ├── DeviceDetector.java
│           └── GeoLocationService.java
├── test-client/
│   └── login-test.html                         # Interface de test
└── README.md
```

## 🚀 Guide de Démarrage Complet

### Prérequis

✅ **Obligatoires** :
- Docker Desktop installé et démarré
- Docker Compose (inclus avec Docker Desktop)
- Connexion Internet (pour télécharger les images Docker)

✅ **Pour compiler l'extension** :
- Java JDK 17 ou supérieur
- Maven 3.6+

### Étape 1 : Vérifier les prérequis

```bash
# Vérifier Docker
docker --version
docker-compose --version

# Vérifier Java (si vous voulez compiler)
java -version
mvn -version
```

### Étape 2 : Cloner ou télécharger le projet

Si vous recevez ce projet en ZIP, extraire-le. Sinon :

```bash
cd /chemin/vers/votre/workspace
# Le projet est déjà dans keycloak-login-notification-demo/
```

### Étape 3 : Compiler l'extension Keycloak

```bash
cd keycloak-login-notification-demo/keycloak-event-listener

# Compiler le projet
mvn clean package

# Vérifier que le JAR est créé
ls -la target/keycloak-login-notification-listener.jar
```

**Résultat attendu** :
```
-rw-r--r-- 1 user user 15M Nov 17 10:30 target/keycloak-login-notification-listener.jar
```

### Étape 4 : Démarrer l'environnement Docker

```bash
# Retourner à la racine du projet
cd ..

# Démarrer les conteneurs
docker-compose up -d

# Vérifier que les conteneurs sont démarrés
docker-compose ps
```

**Résultat attendu** :
```
NAME                IMAGE                              STATUS
keycloak            quay.io/keycloak/keycloak:26.0.7   Up (healthy)
keycloak-postgres   postgres:15-alpine                  Up (healthy)
```

### Étape 5 : Attendre le démarrage complet de Keycloak

```bash
# Suivre les logs de Keycloak
docker-compose logs -f keycloak
```

**Attendre le message** :
```
Keycloak 26.0.7 started in Xms
Listening on: http://0.0.0.0:8080
```

Appuyez sur `Ctrl+C` pour arrêter de suivre les logs.

### Étape 6 : Vérifier que l'extension est chargée

```bash
# Vérifier que le JAR est bien dans le conteneur
docker exec keycloak ls -la /opt/keycloak/providers/

# Vérifier les logs pour voir si l'extension est chargée
docker-compose logs keycloak | grep "login-notification"
```

### Étape 7 : Accéder à la console d'administration Keycloak

1. Ouvrir un navigateur
2. Aller sur : **http://localhost:8080**
3. Cliquer sur "Administration Console"
4. Se connecter avec :
   - **Username** : `admin`
   - **Password** : `admin`

---

## ⚙️ Configuration de Keycloak (ÉTAPE PAR ÉTAPE)

### 🔹 A. Créer le Realm

1. Dans la console admin, cliquer sur le menu déroulant **"master"** (en haut à gauche)
2. Cliquer sur **"Create Realm"**
3. Remplir :
   - **Realm name** : `keypay-demo`
   - **Enabled** : ✅ Coché
4. Cliquer sur **"Create"**

### 🔹 B. Activer le Listener sur le Realm

1. Dans le realm `keypay-demo`, aller dans le menu de gauche :
   - **Realm settings** → Onglet **"Events"**
2. Cliquer sur l'onglet **"Event listeners"**
3. Dans la liste, ajouter : `login-notification-listener`
4. Cliquer sur **"Save"**

**Screenshot attendu** :
```
Event listeners
☑ jboss-logging
☑ login-notification-listener  ← IMPORTANT !
```

### 🔹 C. Créer le Client

1. Dans le menu de gauche, aller dans **"Clients"**
2. Cliquer sur **"Create client"**

**Étape 1 - General Settings** :
- **Client type** : `OpenID Connect`
- **Client ID** : `keypay-demo-client`
- Cliquer sur **"Next"**

**Étape 2 - Capability config** :
- **Client authentication** : `OFF` (client public)
- **Authorization** : `OFF`
- **Standard flow** : ✅ `Enabled` (pour la page HTML)
- **Direct access grants** : ✅ `Enabled` (pour les tests cURL)
- Cliquer sur **"Next"**

**Étape 3 - Login settings** :
- **Valid redirect URIs** : `http://localhost:8080/*`
- **Valid post logout redirect URIs** : `http://localhost:8080/*`
- **Web origins** : `*`
- Cliquer sur **"Save"**

### 🔹 D. Créer l'Utilisateur de Test

1. Dans le menu de gauche, aller dans **"Users"**
2. Cliquer sur **"Create new user"**

**Informations de base** :
- **Username** : `donald.kuete`
- **Email** : `donald.kuete@keypay.cm`
- **Email verified** : ✅ `ON`
- **First name** : `Donald`
- **Last name** : `Kuete`

3. Cliquer sur **"Create"**

**Ajouter l'attribut phoneNumber** :
4. Aller dans l'onglet **"Attributes"**
5. Cliquer sur **"Add attribute"**
6. Remplir :
   - **Key** : `phoneNumber`
   - **Value** : `+237675840531`
7. Cliquer sur **"Save"**

**Définir le mot de passe** :
8. Aller dans l'onglet **"Credentials"**
9. Cliquer sur **"Set password"**
10. Remplir :
    - **Password** : `Test@123`
    - **Password confirmation** : `Test@123`
    - **Temporary** : `OFF` (important !)
11. Cliquer sur **"Save"**
12. Confirmer en cliquant sur **"Save password"**

---

## 🧪 Tests et Validation

### Option 1 : Test avec la Page HTML (Recommandé pour la démo)

1. Ouvrir le fichier `test-client/login-test.html` dans un navigateur
2. Les identifiants sont pré-remplis :
   - Username : `donald.kuete`
   - Password : `Test@123`
3. Cliquer sur **"Se connecter"**
4. Si tout est OK, vous verrez :
   - ✅ Message de succès
   - Le token d'accès (extrait)
   - Confirmation que la notification a été envoyée

### Option 2 : Test avec cURL (Direct Access Grant)

```bash
curl -X POST "http://localhost:8080/realms/keypay-demo/protocol/openid-connect/token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "client_id=keypay-demo-client" \
  -d "username=donald.kuete" \
  -d "password=Test@123" \
  -d "grant_type=password"
```

**Résultat attendu** :
```json
{
  "access_token": "eyJhbGciOiJSUzI1NiIsInR5cCI...",
  "expires_in": 300,
  "refresh_expires_in": 1800,
  "refresh_token": "eyJhbGciOiJIUzI1NiIsInR5cCI...",
  "token_type": "Bearer"
}
```

### Vérifier les Logs du Listener

```bash
# Voir les logs en temps réel
docker-compose logs -f keycloak

# Filtrer uniquement les logs du listener
docker-compose logs keycloak | grep "LOGIN_NOTIFICATION"
```

**Logs attendus** :
```
LOGIN_NOTIFICATION: Login event detected for user: <user-id>
LOGIN_NOTIFICATION: Sending notification for user: donald.kuete@keypay.cm
LOGIN_NOTIFICATION: Payload: {"eventId":"...","sourceType":"USER",...}
LOGIN_NOTIFICATION: Notification sent successfully. Status: 200
```

---

## 📊 Exemple de Payload Envoyée

Voici un exemple de la payload JSON envoyée à l'API de notification :

```json
{
  "eventId": "1255de2b-0038-45d2-8aac-2802f0098d49",
  "sourceType": "USER",
  "sourceId": "b66dea46-7b88-4885-87b4-fdf0ad83a45c",
  "recipient": {
    "userId": "b66dea46-7b88-4885-87b4-fdf0ad83a45c",
    "email": "donald.kuete@keypay.cm",
    "phoneNumber": "+237675840531",
    "deviceToken": "demo_device_token",
    "firstName": "Donald",
    "lastName": "Kuete",
    "preferredLanguage": "fr",
    "timezone": "Africa/Douala"
  },
  "channels": ["WHATSAPP"],
  "templateType": "USER_LOGIN",
  "priority": "CRITICAL",
  "scheduledAt": null,
  "expiresAt": "2025-11-21T05:37:45.595Z",
  "sourceData": {
    "device": "iPhone 16",
    "location": "Yaoundé",
    "loginTime": "2025-11-20T05:37:45.595Z"
  },
  "customData": null
}
```

---

## 🔧 Dépannage

### ❌ Le listener ne s'active pas

**Vérification 1** : Le JAR est-il bien copié ?
```bash
docker exec keycloak ls -la /opt/keycloak/providers/
```

**Vérification 2** : Le listener est-il activé dans le realm ?
- Aller dans `Realm settings` → `Events` → `Event listeners`
- Vérifier que `login-notification-listener` est coché

**Solution** : Redémarrer Keycloak
```bash
docker-compose restart keycloak
```

### ❌ Erreur "User not found"

**Cause** : L'utilisateur n'existe pas ou n'est pas dans le bon realm

**Solution** :
- Vérifier que vous êtes bien dans le realm `keypay-demo`
- Recréer l'utilisateur en suivant la section "Créer l'Utilisateur de Test"

### ❌ L'API de notification ne reçoit rien

**Cause 1** : L'URL de l'API est incorrecte

**Solution** :
- Vérifier l'URL dans `LoginNotificationEventListenerProvider.java`
- Recompiler et redéployer si nécessaire

**Cause 2** : Problème réseau du conteneur

**Solution** :
```bash
# Tester depuis le conteneur
docker exec keycloak curl -I https://notifications.keypay.cm/api/v1/notifications/send
```

### ❌ "Invalid credentials" lors de la connexion

**Cause** : Le mot de passe est temporaire ou incorrect

**Solution** :
1. Aller dans Keycloak → Users → donald.kuete
2. Onglet "Credentials"
3. Supprimer le mot de passe existant
4. Créer un nouveau mot de passe avec `Temporary = OFF`

### ❌ Les logs ne s'affichent pas

**Solution** :
```bash
# Augmenter le niveau de log
docker-compose logs --tail=100 keycloak

# Voir tous les logs
docker-compose logs keycloak > keycloak.log
cat keycloak.log | grep LOGIN_NOTIFICATION
```

---

## 📝 Guide de Démo pour le Chef d'Équipe

### 🎯 Objectif de la Démo

Montrer que lorsqu'un utilisateur se connecte à KeyPay via Keycloak, une notification automatique est envoyée avec les informations de l'appareil et de la localisation.

### 📋 Scénario de Démo (15 minutes)

#### 1. Introduction (2 minutes)

**Dire** :
> "J'ai mis en place un système qui intercepte automatiquement chaque connexion utilisateur dans Keycloak et envoie une notification via notre microservice. Voici comment ça fonctionne..."

**Montrer** : Architecture sur papier ou écran

#### 2. Montrer la Configuration Keycloak (3 minutes)

1. Ouvrir la console Keycloak : http://localhost:8080
2. Montrer le realm `keypay-demo`
3. Aller dans `Realm settings` → `Events` → `Event listeners`
   - **Dire** : "Voici notre listener personnalisé qui intercepte les événements LOGIN"
4. Aller dans `Users` → `donald.kuete`
   - **Montrer** : Les attributs personnalisés (phoneNumber)
   - **Dire** : "Le phoneNumber est récupéré dynamiquement depuis Keycloak"

#### 3. Expliquer le Code (5 minutes)

Ouvrir `LoginNotificationEventListenerProvider.java` :

```java
@Override
public void onEvent(Event event) {
    if (EventType.LOGIN.equals(event.getType())) {
        // C'est ici qu'on intercepte la connexion
        handleLoginEvent(event);
    }
}
```

**Dire** :
> "À chaque connexion, Keycloak génère un événement LOGIN. Notre listener l'intercepte, récupère les infos utilisateur, détecte l'appareil via le User-Agent, géolocalise via l'IP, et construit la payload pour le microservice de notification."

#### 4. Démonstration en Direct (3 minutes)

**Préparer deux terminaux** :

**Terminal 1** : Logs en temps réel
```bash
docker-compose logs -f keycloak | grep "LOGIN_NOTIFICATION"
```

**Terminal 2** : Test de connexion
```bash
curl -X POST "http://localhost:8080/realms/keypay-demo/protocol/openid-connect/token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "client_id=keypay-demo-client" \
  -d "username=donald.kuete" \
  -d "password=Test@123" \
  -d "grant_type=password"
```

**Alternative** : Utiliser la page HTML `login-test.html` (plus visuel)

**Résultat attendu dans les logs** :
```
LOGIN_NOTIFICATION: Login event detected for user: b66dea46-...
LOGIN_NOTIFICATION: Payload: {"eventId":"...","recipient":{"firstName":"Donald",...}}
LOGIN_NOTIFICATION: Notification sent successfully. Status: 200
```

#### 5. Montrer la Payload (2 minutes)

Copier la payload depuis les logs et la formater dans un éditeur JSON :

**Dire** :
> "Voici exactement ce qui est envoyé au microservice de notification. On a toutes les infos nécessaires : le nom, l'email, le téléphone, l'appareil détecté, la localisation et l'heure de connexion."

### 🎓 Points Clés à Mentionner

1. ✅ **Automatique** : Aucune intervention manuelle nécessaire
2. ✅ **Non-bloquant** : La notification est envoyée en asynchrone, n'impacte pas la connexion
3. ✅ **Extensible** : Facile d'ajouter d'autres événements (LOGOUT, REGISTER, etc.)
4. ✅ **Production-ready** : Gestion d'erreurs, logs détaillés, retry possible
5. ✅ **Sécurisé** : Pas de stockage de données sensibles, requêtes HTTPS

### ❓ Questions Potentielles et Réponses

**Q1** : "Et si l'API de notification est down ?"
**R** : Le listener log l'erreur mais ne bloque pas l'authentification. On peut ajouter un système de retry ou queue (RabbitMQ).

**Q2** : "Comment on déploie ça en production ?"
**R** : On compile le JAR, on le copie dans `/opt/keycloak/providers/` sur le serveur Keycloak, et on redémarre Keycloak. C'est tout.

**Q3** : "Peut-on envoyer des notifications pour d'autres événements ?"
**R** : Oui ! Il suffit d'ajouter d'autres types d'événements dans le `onEvent()` : LOGOUT, REGISTER, UPDATE_PASSWORD, etc.

**Q4** : "Ça marche avec l'authentification SSO ?"
**R** : Oui, ça fonctionne avec n'importe quel type d'authentification Keycloak (password, SSO, social login, etc.).

---

## 🛠️ Technologies Utilisées

- **Keycloak 26.0.7** : Serveur d'authentification
- **PostgreSQL 15** : Base de données Keycloak
- **Java 17** : Langage de programmation
- **Maven 3.9+** : Gestionnaire de dépendances
- **Docker & Docker Compose** : Conteneurisation
- **Jackson** : Sérialisation JSON
- **UserAgentUtils** : Détection d'appareil
- **Apache HttpClient 5** : Appels HTTP
- **IP-API** : Géolocalisation gratuite

---

## 📚 Ressources Complémentaires

- [Documentation Keycloak Event SPI](https://www.keycloak.org/docs/latest/server_development/#_events)
- [Keycloak Server Developer Guide](https://www.keycloak.org/docs/latest/server_development/)
- [IP-API Documentation](https://ip-api.com/docs)

---

## 📞 Support

Pour toute question ou problème :
- Consulter les logs : `docker-compose logs keycloak`
- Vérifier la configuration dans la console Keycloak
- Tester l'API de notification manuellement avec Postman

---

## 🎉 Conclusion

Ce système de notification automatique de connexion est :
- ✅ Fonctionnel et testé
- ✅ Prêt pour la production (avec quelques ajustements)
- ✅ Extensible pour d'autres cas d'usage
- ✅ Facile à maintenir et à déboguer

Bonne démo ! 🚀