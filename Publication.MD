# Distribution de WaxyTify

Le dépôt indépendant est [Howaitorufu/Waxytify](https://github.com/Howaitorufu/Waxytify). La casse de Waxytify est importante pour Pages. Toute publication nécessite d'abord l'accord explicite du propriétaire sur l'APK locale. Aucun envoi automatique au dépôt.

## Construction locale sous PowerShell 7

Utiliser le JDK 21, le SDK 36, Build Tools 36.0.0 et le wrapper Gradle 8.13. Définir ANDROID_HOME selon la machine. Depuis la racine du projet, sur le poste de signature, exécuter les commandes suivantes.

```powershell
$env:ANDROID_HOME="$env:LOCALAPPDATA/Android/Sdk"
$env:ANDROID_USER_HOME="$pwd/.android"
$env:GRADLE_USER_HOME="$pwd/.gradle-home"
$env:WAXY_PASS=ConvertFrom-SecureString (ConvertTo-SecureString (Get-Content private/password.dpapi)) -AsPlainText
try {
    ./gradlew.bat --offline testReleaseUnitTest assembleRelease
    if($LASTEXITCODE){throw 'Compilation ou tests en échec'}
} finally { Remove-Item Env:WAXY_PASS }
```

Hors du poste initial, remplir le cache Gradle en retirant --offline. Sans clé, utiliser assembleDebug pour le développement. Le dossier private est exclu des archives et du dépôt. Le certificat RSA de production est propre à WaxyTify. Conserver une sauvegarde chiffrée hors ligne de stable.p12 et du mot de passe dans un coffre distinct. Le fichier password.dpapi dépend du compte Windows et de la machine. Ne jamais afficher le secret dans des journaux. Ne pas remplacer le certificat lors des mises à jour.

## Préparer une version

Chaque version conserve son propre dossier Releases/vX.Y.Z. Placer les fichiers suivis du commit dans le sous-dossier Source, directement consultable, sans compression. Garder à côté l’APK, latest.json, le rapport, les résultats de tests, le commit et les empreintes. Ne jamais copier private, les caches ou le dossier .git. Conserver les dossiers précédents.

1. Incrémenter versionCode et versionName dans app/build.gradle puis compiler et tester. Les données restent dans le même DataStore. Tester la lecture des configurations précédentes à chaque changement de schéma.
2. Copier app/build/outputs/apk/release/app-release.apk vers un nouveau dossier Releases/vX.Y.Z sous le nom WaxyTify.vX.Y.Z.apk. Ne jamais écraser une version déjà approuvée.
3. Générer le manifeste en adaptant les paramètres. Pour la première version, la commande est `python tools/stable.py generate Releases/v0.1.0/WaxyTify.v0.1.0.apk 0.1.0 1 "Première version avec profils, groupes, horaires, exceptions, tuile et widget."`. Le champ mandatory vaut false par défaut. Si true, l'application ne propose pas d'ignorer cette version. L'utilisateur garde le contrôle de l'installation.
4. Exécuter `python tools/stable.py verify Releases/v0.1.0/WaxyTify.v0.1.0.apk`. Vérifier le résultat de apksigner, le certificat épinglé, le package, les deux versions, le poids et le SHA-256. Installer le fichier archivé, effectuer les essais décrits dans Rapport.md et archiver les sources, le manifeste et les résultats. Recueillir l'accord de publication sur cet artefact précis.

## Mise en ligne après accord uniquement

1. Utiliser une copie de travail du dépôt existant et conserver son historique. Examiner les différences. Intégrer uniquement les sources, le wrapper, la documentation, les tests, tools, stable et .github/workflows. Exclure les secrets, les journaux, les caches, les APK et Releases. Vérifier la liste de fichiers avant le commit puis pousser sur main.
2. Activer GitHub Pages avec la source GitHub Actions et vérifier que les fichiers de Release seront accessibles sans authentification. Créer le tag v0.1.0 sur le commit validé, puis une Release stable portant ce tag. Joindre exactement WaxyTify.v0.1.0.apk depuis Releases/v0.1.0 avec ses notes et son empreinte. Contrôler le brouillon puis publier. Ne jamais signer ou reconstruire sur GitHub.
3. Lancer manuellement Distribution Stable depuis main. Le workflow télécharge l'APK officielle et compare les données avec stable/latest.json avant de déployer le dossier stable. Une erreur empêche la mise en ligne du manifeste. En cas d'échec, préserver le canal précédent.
4. Comparer https://howaitorufu.github.io/Waxytify/latest.json au manifeste local et exécuter `python tools/stable.py verify` sans chemin pour vérifier le téléchargement public. Tester sur une version antérieure signée avec la même clé, contrôler la progression, les choix de report, l'autorisation Android d'installation et les données après mise à niveau. Pour corriger une version diffusée, publier un versionCode supérieur.

Références techniques [apksigner](https://developer.android.com/tools/apksigner) et [workflows Pages](https://docs.github.com/en/pages/getting-started-with-github-pages/using-custom-workflows-with-github-pages).
