# SeriesTrack

Application Android en **Jetpack Compose** qui affiche les séries TV de l'API publique
[EpisoDate](https://www.episodate.com/api) : une liste paginée avec recherche, et la fiche détaillée
de chaque série.

| Membre | GitHub |
|---|---|
| Valentin Bracq | _@valentinbracq_ |
| Matthieu Balliste | _@matthieu-tech_ |

**Vidéo de démonstration** (2 min 53) : [YouTube](https://www.youtube.com/watch?v=wf7IfrOSaTc) · **APK de debug** : [SeriesTrack-debug.apk](https://github.com/valentinbracq/mobile-dev-project/releases/download/v1.0/SeriesTrack-debug.apk) ([release v1.0](https://github.com/valentinbracq/mobile-dev-project/releases/tag/v1.0))

## Captures d'écran

| Liste des séries | Recherche | Aucun résultat |
|---|---|---|
| ![Liste](docs/screenshots/01-liste.png) | ![Recherche](docs/screenshots/02-recherche.png) | ![Aucun résultat](docs/screenshots/03-aucun-resultat.png) |

| Fiche détaillée | Épisodes par saison | Erreur réseau |
|---|---|---|
| ![Fiche](docs/screenshots/04-fiche.png) | ![Épisodes](docs/screenshots/05-episodes.png) | ![Erreur](docs/screenshots/06-erreur.png) |

**Tablette (paysage)** : liste et fiche côte à côte

![Tablette](docs/screenshots/07-tablette.png)

## Fonctionnalités

**Écran 1 : liste des séries**
- Barre de recherche en haut (`OutlinedTextField`) avec une icône pour effacer la saisie.
- Sans recherche : séries populaires (`most-popular`) ; avec recherche : résultats (`search`).
- Effacer la recherche ramène aux séries populaires.
- Grille `LazyVerticalGrid` adaptative (`GridCells.Adaptive`) : vignette, nom, chaîne, pays, statut.
- Pagination : la page suivante se charge à l'approche du bas de la grille, sans jamais dépasser
  `pages`, sans doublon ni appel en double.
- États : chargement initial, chargement de la page suivante (indicateur en bas), erreur avec
  « Réessayer » (en plein écran ou en bas de liste), aucun résultat, fin de liste.

**Écran 2 : fiche détaillée**
- Chargée par `show-details` à partir du `permalink` reçu en argument de navigation.
- Affiche, nom, chaîne, pays, statut, dates de début et de fin (« en cours » ou « non communiquée »
  quand l'API n'a pas de date de fin), durée d'un épisode, note.
- Genres en puces dans une `LazyRow`, galerie `pictures` dans une `LazyRow`.
- Description sans balises HTML (`AnnotatedString.fromHtml`), repliable (« Lire la suite »).
- Encart « Prochain épisode » quand `countdown` n'est pas null (date convertie du GMT vers l'heure locale).
- Épisodes groupés par saison avec un `stickyHeader` par saison.
- Toute la fiche défile dans une seule `LazyColumn`.

## Bonus réalisés

| Bonus | Réalisation |
|---|---|
| Recherche en direct avec debounce | La recherche part 600 ms après la dernière frappe (`ShowListViewModel.onQueryChange`). La touche « Rechercher » du clavier la lance immédiatement. |
| Tirer pour rafraîchir | `PullToRefreshBox` sur la grille. La liste reste affichée pendant le rechargement. |
| Mise en page tablette / paysage | À partir de 720 dp de large, la liste et la fiche s'affichent côte à côte (`ListDetailLayout` dans `AppNavHost`). La carte choisie est mise en évidence et le bouton retour ferme d'abord la fiche. |
| Animations | `animateItem()` sur les cartes, `AnimatedContent` entre chargement, erreur et contenu, `AnimatedVisibility` sur l'icône d'effacement, `animateContentSize` sur la description, transitions glissées entre les écrans. |

## Étape 0 : structure JSON

Les notes complètes (champs, types, champs nullables, pièges) sont dans
[`docs/etape-0-api.md`](docs/etape-0-api.md), avec les réponses brutes dans `docs/api-samples/`.

Points marquants :
- `pages` vaut 0 pour une recherche sans résultat, et l'API renvoie des séries même au-delà de
  `pages` : l'arrêt de la pagination est géré par l'application.
- `show-details` d'une série inconnue renvoie `{"tvShow": []}` (un tableau au lieu d'un objet),
  traité par un `JsonDeserializer` dédié.
- `rating` arrive en texte (`"9.1052"`) ou en nombre (`0`) ; `description` contient du HTML ;
  `end_date`, `countdown` et `youtube_link` peuvent être `null` ; les dates sont en GMT.

## Architecture

MVVM avec une seule activité et Navigation Compose. Les écrans ne parlent qu'à leur ViewModel,
seul le Repository appelle l'API, et rien n'est stocké sur l'appareil (ni base de données, ni
DataStore, ni SharedPreferences ; le cache disque d'images de Coil est désactivé).

```
Écran (Composable) ──événements──▶ ViewModel ──▶ ShowRepository ──▶ Retrofit ──▶ API EpisoDate
       ▲                              │
       └──── StateFlow<UiState> ◀─────┘  (sealed interface Loading / Success / Error)
```

```
com.example.seriestrack
├── MainActivity.kt                 setContent { SeriesTrackTheme { AppNavHost() } }
├── SeriesTrackApp.kt               Coil sans cache disque
├── navigation
│   ├── Routes.kt                   @Serializable ShowList, ShowDetail(permalink)
│   └── AppNavHost.kt               NavHost, transitions, mise en page tablette
├── data
│   ├── model                       ShowListResponse, TvShow, ShowDetailsResponse, ShowDetails (+ Episode, Countdown)
│   ├── remote                      EpisodateApi (3 endpoints), RetrofitInstance, ShowDetailsResponseDeserializer
│   └── repository                  ShowRepository : appelle l'API, renvoie Result<T>
└── ui
    ├── list                        ShowListUiState, ShowListViewModel, ShowListScreen, ShowCard
    ├── detail                      ShowDetailUiState, ShowDetailViewModel, ShowDetailScreen
    ├── components                  LoadingView, ErrorView, EmptyView, Status, ErrorKind
    ├── util                        Formatters (dates, note, statut)
    └── theme                       couleurs et thème Material 3
```

Choix techniques :
- **Navigation** : routes typées `@Serializable` ; `ShowDetailViewModel` lit le permalink avec
  `savedStateHandle.toRoute<ShowDetail>()`. Les écrans ne reçoivent jamais le `NavController`,
  seulement des lambdas (`onShowClick`, `onBack`).
- **Pagination** dans `ShowListViewModel` : page courante, nombre total de pages, liste cumulée
  (`distinctBy { it.id }`) ; un seul `Job` de chargement à la fois ; une nouvelle recherche annule
  le chargement en cours et repart de la page 1.
- **Erreurs** : le Repository renvoie un `Result<T>` ; le ViewModel le traduit en `ErrorKind`
  (réseau, serveur, introuvable), dont l'écran affiche le message depuis `strings.xml`.
- **Listes** : `key` stable sur chaque `items` (l'`id` de la série dans la grille).
- **Previews** : carte de série, état d'erreur, liste, fiche détaillée.
- **Tests** : `JsonParsingTest` vérifie le parsing des réponses réelles de l'API (`./gradlew test`).

## Lancer le projet

```bash
./gradlew assembleDebug        # APK : app/build/outputs/apk/debug/app-debug.apk
./gradlew test                 # tests unitaires
```

Pile technique : Kotlin, Jetpack Compose, Material 3, minSdk 24, Retrofit + Gson, Coil,
Navigation Compose, kotlinx.serialization, ViewModel + StateFlow.

## Répartition du travail

| Membre | Commit | Contenu |
|---|---|---|
| Valentin Bracq | Initialisation du projet Android | Configuration Gradle et dépendances, manifest, ressources (`strings.xml`, icônes), `MainActivity`, `SeriesTrackApp` (Coil sans cache disque), thème Material 3 |
| Valentin Bracq | Couche données | Étape 0 (étude de l'API, `docs/`), modèles, `EpisodateApi`, `RetrofitInstance`, `ShowDetailsResponseDeserializer`, `ShowRepository`, tests de parsing JSON |
| Matthieu Balliste | Écran liste et navigation | Navigation typée (`Routes`, `AppNavHost`, mise en page tablette), composants communs (chargement, erreur, vide, statut), écran liste : recherche, grille, pagination, `ShowListViewModel` |
| Matthieu Balliste | Écran détail | Fiche détaillée (`ShowDetailScreen`, `ShowDetailViewModel`), épisodes par saison, prochain épisode, formatage des dates et notes, captures d'écran |
