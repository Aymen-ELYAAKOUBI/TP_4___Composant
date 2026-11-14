# TP N° 4 — Composants Android (M205)

Une application Android complète développée en **Kotlin** regroupant les 4 exercices du **TP N° 4 — Composants Android** (Année 2024/2025 - Filière Développement Mobile).

L'application utilise une interface moderne basée sur **Material Design 3**, avec un système d'onglets (`TabLayout` + `ViewPager2`) permettant de naviguer facilement entre les 4 exercices.

---

## 📱 Aperçu des Exercices

### 📍 Exercice 1 : Géolocalisation (`FusedLocationProviderClient`)
* **Objectif** : Obtenir les coordonnées GPS (latitude et longitude) de l'utilisateur.
* **Composants clés** :
  * API Google Play Services [`FusedLocationProviderClient`](https://developer.android.com/training/location/retrieve-current).
  * Vérification et demande dynamique des permissions à l'exécution.
  * Affichage de la latitude, longitude, précision et fournisseur dans un `TextView`.
* **Permissions requises** :
  * `android.permission.ACCESS_FINE_LOCATION`
  * `android.permission.ACCESS_COARSE_LOCATION`

### 🌐 Exercice 2 : Connexion Réseau & API HTTP (`ConnectivityManager` & `HttpURLConnection`)
* **Objectif** : Vérifier le statut de la connexion réseau et télécharger des données JSON depuis une API REST publique.
* **Composants clés** :
  * Vérification du réseau avec `ConnectivityManager` et `NetworkCapabilities`.
  * Exécution d'une requête HTTP GET asynchrone via `HttpURLConnection` (sur `Dispatchers.IO`).
  * API utilisée : `https://jsonplaceholder.typicode.com/todos/1`.
  * Gestion des exceptions (absence de connexion, erreurs HTTP, timeouts).
* **Permissions requises** :
  * `android.permission.INTERNET`
  * `android.permission.ACCESS_NETWORK_STATE`

### 📞 Exercice 3 : Accès aux Contacts et Appels Téléphoniques
* **Objectif** : Lire le répertoire téléphonique de l'appareil et pouvoir appeler un contact sélectionné.
* **Composants clés** :
  * Requête `ContentResolver` sur `ContactsContract.CommonDataKinds.Phone.CONTENT_URI`.
  * Affichage des noms et numéros dans un `RecyclerView`.
  * Déclenchement direct d'un appel téléphonique via `Intent(Intent.ACTION_CALL)` ou ouverture du pavé numérique `Intent(Intent.ACTION_DIAL)`.
* **Permissions requises** :
  * `android.permission.READ_CONTACTS`
  * `android.permission.CALL_PHONE`

### 📶 Exercice 4 : Bluetooth & Découverte d'Appareils (`BluetoothAdapter`)
* **Objectif** : Gérer le Bluetooth, activer le contrôleur et découvrir les appareils à proximité.
* **Composants clés** :
  * Utilisation de `BluetoothAdapter.getDefaultAdapter()`.
  * Activation du Bluetooth via `Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)`.
  * Recherche d'appareils avec `bluetoothAdapter.startDiscovery()`.
  * Interception des événements de découverte avec `BroadcastReceiver` (`BluetoothDevice.ACTION_FOUND`).
  * Affichage des appareils appairés et découverts dans un `RecyclerView`.
* **Permissions requises** :
  * `android.permission.BLUETOOTH`
  * `android.permission.BLUETOOTH_ADMIN`
  * `android.permission.BLUETOOTH_CONNECT`
  * `android.permission.BLUETOOTH_SCAN`
  * `android.permission.ACCESS_FINE_LOCATION`

---

## 🛠 Structure du Projet

```text
app/src/main/
├── java/com/example/tp_4___composant/
│   ├── MainActivity.kt                  # Activité principale (TabLayout + ViewPager2)
│   ├── Exo1LocationFragment.kt          # Logique Géolocalisation (Ex 1)
│   ├── Exo2NetworkFragment.kt           # Logique Réseau & API (Ex 2)
│   ├── Exo3ContactsFragment.kt          # Logique Contacts & Appel (Ex 3)
│   ├── ContactAdapter.kt                # Adaptateur RecyclerView Contacts
│   ├── ContactItem.kt                   # Modèle de données Contact
│   ├── Exo4BluetoothFragment.kt         # Logique Bluetooth & Découverte (Ex 4)
│   ├── BluetoothDeviceAdapter.kt        # Adaptateur RecyclerView Bluetooth
│   └── BluetoothDeviceItem.kt           # Modèle de données Appareil Bluetooth
├── res/
│   ├── layout/
│   │   ├── activity_main.xml
│   │   ├── fragment_exo1_location.xml
│   │   ├── fragment_exo2_network.xml
│   │   ├── fragment_exo3_contacts.xml
│   │   ├── item_contact.xml
│   │   ├── fragment_exo4_bluetooth.xml
│   │   └── item_bluetooth_device.xml
│   └── values/
│       └── strings.xml
└── AndroidManifest.xml                  # Déclaration de toutes les permissions et composants
```

---

## ⚙️ Prérequis & Compilation

* **Android Studio** : Ladybug / 2024.2.1+ ou 2026.2.2+
* **JDK** : 17 ou supérieur
* **Min SDK** : API 29 (Android 10)
* **Target SDK** : API 37

### Compilation via la ligne de commande :

```bash
# Compiler l'application en mode Debug
./gradlew assembleDebug
```

---

## 📌 Initialisation & Push Git

Si le projet n'est pas encore lié à un dépôt Git distant (ex: GitHub / GitLab) :

```bash
# 1. Initialiser le dépôt Git local
git init

# 2. Ajouter les fichiers au suivi Git
git add .

# 3. Créer le premier commit
git commit -m "feat: Implementation complete du TP N°4 Composants Android (Ex 1 à 4)"

# 4. Associer à votre dépôt distant (remplacer par votre URL)
git remote add origin https://github.com/VOTRE_NOM_UTILISATEUR/TP_4___Composant.git

# 5. Nommer la branche principale main et pusher
git branch -M main
git push -u origin main
```
