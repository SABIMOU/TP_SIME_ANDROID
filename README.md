# StackOverflow MVVM : modèle d'application Android

Application Android qui affiche les dernières questions de Stack Overflow. Elle sert de modèle commenté pour une architecture **MVVM et Clean Architecture** avec Hilt, Retrofit et Room (cours de données mobiles, Master 2 SIME, Université de Rouen Normandie).

Le dépôt [TP_ANDROID](https://github.com/SABIMOU/TP_ANDROID) contient la version construite TP après TP, avec l'envoi de SMS. Celui-ci sépare plus strictement les couches.

## Architecture

```
app/src/main/java/fr/mastersid/etudiant/template/
├── domain/        # modèle et contrats, Kotlin pur
├── data/          # API Retrofit (DTO), base Room (entités), conversions, repository
├── di/            # modules Hilt
└── presentation/  # ViewModel, état de l'écran, interface Compose
```

L'API, la base et le domaine ont chacun leur modèle (`QuestionDto`, `QuestionEntity`, `Question`), reliés par `QuestionMapper`. L'écran n'observe que la base : il reste utilisable hors ligne.

Le [guide](docs/GUIDE.md) explique chaque fichier et les pièges rencontrés.

## Lancer

JDK 17 ou plus récent et SDK Android 35 :

```bash
./gradlew installDebug
```

## Tests

```bash
./gradlew testDebugUnitTest
```
