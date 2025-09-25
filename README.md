# 📧 Système d'Alertes Email - Changements Apportés

## 🎯 Objectif
Implémentation d'un système complet d'alertes prix avec envoi d'emails réels aux utilisateurs lorsque le prix d'un produit descend en dessous du seuil défini.

---

## 🚀 Nouvelles Fonctionnalités Ajoutées

### 1. **Service d'Envoi d'Emails** 📬
- **Fichier créé** : `EmailService.java`
- **Fonctionnalités** :
  - Envoi d'email de confirmation lors de la création d'une alerte
  - Envoi d'email d'alerte quand le prix cible est atteint
  - Templates d'emails personnalisés avec emojis et informations détaillées

### 2. **Surveillance Automatique des Prix** 🔍
- **Fichier créé** : `PriceMonitoringService.java`
- **Fonctionnalités** :
  - Vérification automatique des prix toutes les heures (`@Scheduled`)
  - Comparaison avec les alertes actives
  - Désactivation automatique des alertes après envoi (évite le spam)
  - Logs détaillés pour le suivi

### 3. **Configuration SMTP** ⚙️
- **Fichier modifié** : `application.properties`
- **Ajouts** :
  - Configuration Gmail SMTP
  - Support pour Mailtrap (tests)
  - Paramètres de sécurité (STARTTLS, authentification)
  - Mode debug pour diagnostiquer les problèmes

### 4. **Endpoint de Test** 🧪
- **Fichier modifié** : `PriceAlertsController.java`
- **Nouveau endpoint** : `GET /api/alerts/test-email?email=xxx`
- **Utilité** : Tester l'envoi d'emails sans créer d'alerte

---

## 🔧 Modifications Techniques

### Backend (Spring Boot)

#### 1. **Dépendances Ajoutées**
```gradle
// build.gradle
implementation 'org.springframework.boot:spring-boot-starter-mail'
```

#### 2. **Services Créés**

##### `EmailService.java`
```java
@Service
public class EmailService {
    // Méthodes principales :
    - sendPriceAlert()          // Alerte prix atteint
    - sendAlertConfirmation()   // Confirmation création alerte
}
```

##### `PriceMonitoringService.java`
```java
@Service
public class PriceMonitoringService {
    // Méthodes principales :
    - checkPriceAlerts()    // Vérification automatique (toutes les heures)
    - testAlert()           // Test manuel
}
```

#### 3. **Contrôleur Modifié**

##### `PriceAlertsController.java`
- **Injection** : `EmailService` ajouté
- **Méthode modifiée** : `createAlert()` - envoi email de confirmation
- **Nouvelle méthode** : `testEmail()` - endpoint de test

#### 4. **Repository Étendu**

##### `PriceAlertsRepository.java`
```java
// Nouvelle méthode ajoutée :
List<PriceAlerts> findByIsActive(Boolean isActive);
```

#### 5. **Application Principale**

##### `ClimateAppApplication.java`
```java
@EnableScheduling  // Activation des tâches planifiées
```

---

## 🏗️ Architecture du Système d'Alertes

```
┌─────────────────┐    ┌──────────────────┐    ┌─────────────────┐
│   Frontend      │───▶│   Backend        │───▶│   Email         │
│   (Angular)     │    │   (Spring Boot)  │    │   Service       │
└─────────────────┘    └──────────────────┘    └─────────────────┘
         │                        │                       │
         │              ┌─────────▼─────────┐            │
         │              │ PriceMonitoring   │            │
         │              │ Service           │            │
         │              │ (Cron Job)        │            │
         └──────────────▶└───────────────────┘            │
                                  │                       │
                        ┌─────────▼─────────┐            │
                        │   Database        │            │
                        │   (MySQL)         │            │
                        │   - price_alerts  │◀───────────┘
                        │   - products      │
                        │   - price_history │
                        └───────────────────┘
```

---

## 📋 Configuration Requise

### 1. **Gmail (Option 1 - Recommandée)**
```properties
# application.properties
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your.email@gmail.com
spring.mail.password=YOUR_16_CHAR_APP_PASSWORD
```

**Étapes pour Gmail :**
1. Activer l'authentification à 2 facteurs
2. Générer un "Mot de passe d'application" 
3. Utiliser ce mot de passe (16 caractères) dans la config

### 2. **Mailtrap (Option 2 - Tests)**
```properties
spring.mail.host=sandbox.smtp.mailtrap.io
spring.mail.port=2525
spring.mail.username=YOUR_MAILTRAP_USERNAME
spring.mail.password=YOUR_MAILTRAP_PASSWORD
```

---

## 🧪 Tests et Validation

### 1. **Test d'Envoi d'Email**
```
GET http://localhost:8080/api/alerts/test-email?email=test@example.com
```
**Résultat attendu :** "Email de test envoyé avec succès"

### 2. **Test Création d'Alerte**
```json
POST http://localhost:8080/api/alerts
{
    "email": "user@example.com",
    "product": { "id": 1 },
    "targetPrice": 1000.0
}
```
**Résultat attendu :** Email de confirmation reçu

### 3. **Test Surveillance Automatique**
- Les prix sont vérifiés **toutes les heures**
- Logs visible dans la console Spring Boot : "🔍 Vérification des alertes prix..."

---

## 📊 Templates d'Emails

### Email de Confirmation
```
✅ Alerte Prix Activée - [Nom Produit]

Bonjour,

Votre alerte prix a été créée avec succès !

📱 Produit: [Nom]
🎯 Prix seuil: [Prix] TND

Nous vous enverrons un email dès que le prix descendra en dessous de votre seuil.
```

### Email d'Alerte Prix
```
🔔 Alerte Prix - [Nom Produit]

Bonne nouvelle ! Le prix du produit que vous suivez a baissé !

📱 Produit: [Nom]
💰 Nouveau prix: [Prix] TND
🎯 Votre seuil: [Seuil] TND
💵 Économie: [Différence] TND

🔗 Voir le produit: [URL]
```

---

## 🐛 Résolution des Problèmes Courants

### 1. **"Username and Password not accepted"**
- **Cause** : Mot de passe Gmail normal utilisé
- **Solution** : Utiliser un mot de passe d'application Gmail

### 2. **"Email envoyé avec succès" mais pas reçu**
- **Cause** : Configuration SMTP incorrecte
- **Solution** : Vérifier les paramètres Gmail ou utiliser Mailtrap pour les tests

### 3. **Alertes pas déclenchées automatiquement**
- **Cause** : `@EnableScheduling` manquant
- **Solution** : Vérifier que l'annotation est présente dans `ClimateAppApplication.java`

---

## 📈 Améliorations du Système de Prix

### 1. **Affichage de la Source avec Meilleur Prix**
- **Fichier modifié** : `CheapestProductsComponent.ts`
- **Fonctionnalité** : Affiche la source réelle du meilleur prix (pas la source originale)
- **Méthode ajoutée** : `getBestPriceSource()`

### 2. **Élimination des Doublons**
- **Fichier modifié** : `ProductServiceImpl.java`
- **Méthode modifiée** : `getCheapestProducts()`
- **Logique** : Groupe les produits par marque+BTU et garde celui avec le meilleur prix

### 3. **Bouton "Acheter" Intelligent**
- **Fichier modifié** : `product-detail-page.component.html/ts`
- **Fonctionnalité** : Le bouton pointe vers le site avec le meilleur prix
- **Endpoint ajouté** : `/api/products/{id}/best-price-product`

---

## 🎯 Résumé des Bénéfices

### ✅ Avant
- Alertes stockées en base mais pas d'envoi d'email
- Message "vous recevrez un email" mais fonctionnalité inexistante
- Prix affichés sans logique de meilleur prix

### 🚀 Après
- **Emails réels** envoyés (confirmation + alertes)
- **Surveillance automatique** des prix (toutes les heures)
- **Meilleur prix** calculé et affiché correctement
- **Tests faciles** avec endpoint dédié
- **Logs détaillés** pour le debugging
- **Configuration flexible** (Gmail/Mailtrap)

---

## 🔄 Prochaines Étapes Possibles

1. **Interface de Gestion** : Page admin pour voir toutes les alertes
2. **Fréquence Configurable** : Permettre à l'utilisateur de choisir la fréquence de vérification
3. **Templates Personnalisés** : Interface pour modifier les templates d'emails
4. **Statistiques** : Graphiques sur les alertes créées/déclenchées
5. **Notifications Push** : Alternative aux emails via WebSocket

---

**📝 Note :** Ce système est maintenant pleinement fonctionnel et envoie de vrais emails aux utilisateurs !
