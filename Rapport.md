# WaxyTify 0.1.3 · Diagnostic du filtrage

Code 4. Le bouton Don ouvre Ko-fi dans le navigateur externe. Vérification visuelle de l’en-tête à 320 et 360 dp sur BlueStacks.

Une demande correspond au retour sans exception de cancelNotification. Une confirmation exige un rappel onNotificationRemoved avec REASON_LISTENER_CANCEL, la même clé et le même postTime sous 30 secondes. Un geste utilisateur ou un retrait par l’application source ne confirme rien. Android ne précise pas quel écouteur a annulé la notification. Les compteurs sont globaux. Les demandes historiques, déconnexions, remplacements et rappels tardifs peuvent laisser un écart. Une nouvelle publication reste possible après un retrait.

Dans Réglages, la dernière décision concerne une application ciblée par un groupe actif, hors exception. Elle reste en mémoire et peut être remplacée. Aucun texte de message ne figure dans ce diagnostic. Une absence de changement ne prouve pas qu’un appel a été bloqué.

Le service intervient après publication. Une bannière ou une sonnerie peut déjà avoir eu lieu. Une activité lancée en plein écran peut rester visible après le retrait. Le service ne raccroche pas un appel et ne ferme pas une interface de l’application source. Les notifications antérieures à l’activation restent en place, sauf nouvelle publication ou modification. Les résumés sont protégés pour éviter les retraits indirects.

Le téléphone par défaut et les applications système sont exclus. Les catégories call, missed_call et alarm, les modèles CallStyle, les intentions plein écran, les notifications non effaçables, persistantes, insistantes ou de service au premier plan et les catégories essentielles restent protégés. La catégorie call peut désigner la téléphonie ou la VoIP. Un message ordinaire effaçable d’une application VoIP suit les règles du groupe. Les métadonnées de Snapchat sur le S26 Ultra restent inconnues.

### Validation locale

15 tests JVM réussis. BlueStacks Android 9 déverrouillé, sonde Alpha du groupe forcé actif. Le premier essai a montré la disparition de plusieurs notifications après création du résumé automatique. Après protection des résumés, les messages 52 et 56 ont disparu de la liste active. Les compteurs ont progressé chacun de deux. Le message 51 antérieur à l’activation, la simulation call 53, alarm 54 et le message persistant 55 sont restés présents. Aucun appel ni réveil réel dans cet essai.

### Vérification restante sur le Galaxy

Avec la version de diagnostic, vérifier le service connecté, le groupe actif et les exceptions. Relever les deux compteurs avant chaque essai. Envoyer séparément un message Snapchat puis un appel vidéo, d’abord appareil déverrouillé puis verrouillé. Noter l’heure, le son, la bannière ou le plein écran, la présence dans le volet après 30 secondes, la dernière décision et les variations des compteurs. Refaire avec une notification présente avant activation, puis contrôler un appel téléphonique et une alarme de test.

Références Android [NotificationListenerService](https://developer.android.com/reference/android/service/notification/NotificationListenerService), [CallStyle](https://developer.android.com/develop/ui/compose/notifications/call-style) et [alertes plein écran](https://developer.android.com/develop/ui/compose/notifications/create-notification).

# WaxyTify 0.1.2 · Validation locale

VersionCode 3. Dans le Dialog plein écran des groupes, les actions occupent une rangée fixe protégée par safeDrawing. Seul le contenu défile, même sous 280 dp de hauteur disponible. Les profils et le sélecteur commun aux groupes et exceptions utilisent la même disposition. Les dialogues système de sélection horaire restent inchangés.

Compilation locale signée et 11 tests JVM réussis. Signature, package, taille, empreinte et alignement vérifiés. Mise à niveau de la 0.1.1 sur BlueStacks API 28. Contrôle visuel en portrait 720 × 1560 avec clavier ouvert pour la création et la modification des groupes, les profils et le sélecteur. Création du groupe Essai avec une application et planning de 22 h à 7 h. Test qa/check-header.ps1 avec -Keyboard avant et après défilement. Les actions restent en haut.

Navigation gestuelle non validée. Les émulateurs API 36 et 29 ne démarrent pas en mode logiciel sur ce poste. Contrôle sur One UI encore nécessaire. Aucune publication.

# WaxyTify 0.1.1 · Validation locale du 26 décembre 2026

Package fr.waxy.waxytify, code 2, 20 032 245 octets. SHA-256 ed51702925ef6b28b81f38bd0441504709288fb6480cca7377e40fb05b729012. Signature APK v2 RSA 4096 identique à la v0.1.0, alignement vérifié. Publication en attente d’accord.

Le formulaire défilait déjà. Sheet ouvre une fenêtre distincte qui gardait le réglage système par défaut tout en appliquant les marges Compose. Le mode bord à bord de Main ne configure pas cette fenêtre. Le correctif désactive l’ajustement automatique de cette fenêtre et utilise safeDrawing une seule fois pour les barres, les découpes et le clavier. La cause précise sur One UI reste à confirmer. Aucun Scaffold dans ce parcours. Les actions restent hors du contenu défilant. En faible hauteur, le titre défile aussi. La recherche et les filtres défilent avec les applications. Revue des dialogues Material de profil, de suppression et de mise à jour, du sélecteur horaire Android et du panneau compact.

Les 11 tests JVM passent, dont les horaires à minuit, les exceptions, la pause, les groupes simultanés et la persistance. Compilation locale release et lintVital réussis.

Sur BlueStacks API 28, installation de la v0.1.0 puis remplacement par la v0.1.1 signée. Le groupe Avant a conservé son application et son mode. Création du groupe Apres, sélection d’une application, modification en ApresTest, enregistrement clavier ouvert. Deux groupes forcés actifs dans la tuile, activation et pause, ajout d’une exception et contrôle après relance. Accès aux notifications non accordé pour cet essai.

Contrôle des limites du bouton via qa/check-footer.ps1 -Serial SERIAL avec -Keyboard si le clavier est visible. Éditeur en 1920×1080 et 1080×1920 avec et sans clavier, puis 1280×800 avec clavier. Sélecteur en paysage avec et sans clavier. Aucune intersection mesurée avec le clavier. La barre inférieure était absente sur cet émulateur.

À vérifier sur One UI en navigation gestuelle puis à trois boutons, dans les deux orientations, avec et sans clavier. Créer et modifier un groupe, faire défiler les horaires, choisir plusieurs applications, valider, renommer un profil et contrôler les actions du bas. Vérifier le widget et le filtrage réel. Après publication, tester depuis la v0.1.0 la détection, le téléchargement et la mise à niveau intégrée avec conservation des réglages.

# WaxyTify 0.1.0 · Rapport local du 26 décembre 2026

APK installable fr.waxy.waxytify, code 1, 20 028 241 octets. SHA-256 842fe4ded48e2b761b28036e9dc3269e7b5467d85d254cdf2000734ec62fedea. Signature APK v2 RSA 4096 vérifiée. Le dossier Releases/v0.1.0 contient la distribution locale. Aucun envoi GitHub.

## Prise en main sur le Galaxy

1. Installer l'APK en autorisant temporairement sa source si nécessaire. Dans WaxyTify, ouvrir Réglages puis Gérer l'accès. Android présente une permission étendue de lecture des notifications. Le service utilise leurs métadonnées et ne stocke aucun texte de message.
2. Choisir le profil puis créer un groupe. Cocher les applications, valider, choisir un mode et enregistrer. Activer l'interrupteur général. Les groupes sont indépendants et les exceptions globales l'emportent. Un interrupteur de groupe impose un mode forcé. Le bouton Auto restaure son planning. La pause générale conserve ces choix.
3. Dans Réglages, demander l'ajout de la tuile. Si nécessaire, modifier manuellement le panneau rapide. Appuyer pour choisir un profil, basculer les groupes ou tout suspendre. L'appui long cible les réglages. Le widget ouvre aussi le panneau compact.
4. En cas de déconnexion, vérifier l'accès et les restrictions de batterie One UI. L'indicateur Android de restriction en arrière-plan ne détecte pas toutes les optimisations Samsung.

## Réalisation

- Kotlin 2.2.21, Android Gradle Plugin 8.11.1, Gradle 8.13, Compose BOM 2024.02.00, Material 3 1.2.0, DataStore Preferences 1.0.0. Android 9 minimum, compilation et cible API 36. Dépendances résolues hors ligne et compilation release réussie. Versions choisies selon le cache local. Pas d'audit exhaustif de sécurité des dépendances.
- Thèmes système, clair et sombre, profils Maison, Travail, Sommeil et Gaming vides au départ. Création, modification, duplication et suppression sans plafond applicatif. Recherche, tri français, icônes et filtres sur les applications visibles. Une application absente des groupes reste autorisée.
- Un créneau par groupe, jours de départ, début inclus, fin exclue. Les créneaux traversant minuit se terminent le lendemain. Les heures identiques sont refusées. Plusieurs groupes peuvent couvrir différents créneaux d'une application. L'heure et le fuseau locaux sont relus à chaque nouvelle notification et sur l'écran. Aucun réveil exact ni tâche de démarrage requis. Une notification déjà présente avant le créneau reste en place.
- Les applications système, le téléphone par défaut, les notifications non effaçables, les services au premier plan, les intentions plein écran et diverses catégories sensibles sont protégés. Cette politique conservatrice laisse aussi passer des notifications ordinaires d'applications préinstallées. Une application tierce mal catégorisée peut échapper aux protections. Ajouter les applications essentielles aux exceptions. Toute configuration illisible suspend le moteur.
- Android communique la notification après publication. Un son, une vibration ou une bannière peuvent précéder le retrait. Le compteur mesure les demandes de retrait, sans garantie de suppression par le système. Aucun accès root, ADB, accessibilité ou modification du mode Ne pas déranger pour l'utilisation. ADB a servi uniquement aux tests.
- Le filtrage fonctionne hors ligne. La vérification Stable contacte GitHub Pages au premier lancement du processus et sur demande. GitHub reçoit les métadonnées réseau habituelles. Aucun compte, publicité ou suivi intégré. Le téléchargement est soumis au contrôle de la taille, du SHA-256, du package, des versions et du certificat du paquet installé. L'installation requiert une action Android.

## Vérifications réellement effectuées

- 11 tests JVM réussis sur la compilation finale, zéro échec. Groupes communs, modes forcés, suspension, changement de profil, exception, application inconnue, permission, protections, chevauchement, minuit, fuseau, configuration incorrecte, sérialisation et URL de mise à jour. Voir le XML joint.
- BlueStacks Pie64, Android 9 API 28. Installation de la release signée et création du groupe Jeux depuis l'interface. Deux applications de test Java distinctes ont publié de véritables notifications Android. Après deux incidents du processus BlueStacks lors de l'installation de sondes avec lanceur, des sondes sans lanceur ont permis de mener les essais. Les sources sont dans qa. Pour régénérer les sondes sous PowerShell 7, exécuter ./qa/probes.ps1, installer les deux APK de .qa sur un émulateur API 28 et lancer par exemple adb shell am start -n fr.waxy.probealpha/qa.Notify --ei id 21 --es cat msg. Utiliser aussi probebeta, call et alarm avec des identifiants distincts.
- Sur les builds locaux successifs, Alpha a été retirée avec deux groupes communs puis avec un seul. L'exception Alpha, le profil Travail, Tout désactiver et la révocation d'accès ont chacun laissé passer une notification. L'arrêt forcé et la relance ont conservé les données. Après blocage du redémarrage ADB, une fermeture et relance de l'instance BlueStacks a produit un nouvel identifiant de démarrage. Deux groupes, leurs états, une exception et quatre demandes de retrait étaient toujours présents. L'accès avait été révoqué avant ce redémarrage.
- L'action Android de préférences de tuile a ouvert Réglages. Ajout et clic via les commandes système de test, fenêtre compacte, sélecteur, interrupteur et pause validés. Réinstallation signée par-dessus la version précédente de même code avec conservation des données.
- Sur l'APK finale archivée après correction de la casse GitHub, les deux groupes actifs ciblaient Alpha. La notification ordinaire 21 a disparu, Beta 22 et les notifications Alpha 23 et 24 de catégories call et alarm sont restées. Le compteur est passé de 4 à 5. La tuile a ouvert le panneau et le passage à Travail a laissé apparaître Alpha 25. Vérification par la liste des notifications Android. Accès de test révoqué, tuile et trois applications de test retirées de l'émulateur.

## À confirmer

Aucun Galaxy S26 Ultra connecté. Vérifier sur One UI le rendu, l'appui long physique, l'ajout Android 13+, le verrouillage, le widget, les restrictions de batterie, la reconnexion après démarrage avec accès accordé, les changements d'heure réels, la latence et les sons. Les essais call et alarm ne simulent ni un véritable appel téléphonique ni le déclenchement d'un réveil ou d'une alerte d'urgence. La chaîne publique Pages, le workflow distant et l'installation d'une version supérieure restent à tester après autorisation. La première version ne possède pas encore de mise à jour publique.

Documentation [TileService](https://developer.android.com/develop/ui/views/quicksettings-tiles) et [NotificationListenerService](https://developer.android.com/reference/android/service/notification/NotificationListenerService).
