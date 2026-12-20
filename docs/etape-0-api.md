# Étape 0 : structure JSON relevée sur l'API EpisoDate

Les réponses ont été relevées le 20/12/2026 en ouvrant chaque URL et en comparant plusieurs séries
(populaires, résultats de recherche, séries en cours et terminées). Les réponses brutes sont dans
[`docs/api-samples/`](api-samples/).

URL de base : `https://www.episodate.com/api/`, en GET, sans authentification. Les réponses sont en
cache 60 minutes côté serveur.

## Listes : `most-popular?page=N` et `search?q=texte&page=N`

```json
{
  "total": 30420,
  "page": 1,
  "pages": 1521,
  "tv_shows": [
    {
      "id": 35624,
      "name": "The Flash",
      "permalink": "the-flash",
      "start_date": "2014-10-07",
      "end_date": null,
      "country": "US",
      "network": "The CW",
      "status": "Ended",
      "image_thumbnail_path": "https://static.episodate.com/images/tv-show/thumbnail/35624.jpg"
    }
  ]
}
```

| Champ | Type relevé | Remarques |
|---|---|---|
| `total` | nombre | nombre total de séries |
| `page` | nombre | page renvoyée (commence à 1) |
| `pages` | nombre | nombre total de pages ; **vaut 0** quand la recherche ne trouve rien |
| `tv_shows` | tableau | 20 séries par page, tableau vide si aucun résultat |
| `id` | nombre | unique ; sert de `key` dans la grille |
| `name`, `permalink`, `country`, `network`, `status` | texte | `status` relevé : `Running`, `Ended` |
| `start_date` | texte ou **null** | format `yyyy-MM-dd` |
| `end_date` | texte ou **null** | null pour une série en cours |
| `image_thumbnail_path` | texte | URL complète, image 166 × 250 px |

Pièges relevés :
- **Une page au-delà de `pages` renvoie quand même des séries** (`most-popular?page=99999`) : c'est
  à l'application de s'arrêter à `pages`.
- `search` est une recherche approximative ; 20 résultats par page comme `most-popular`.

## Détail : `show-details?q=permalink`

```json
{
  "tvShow": {
    "id": 29560,
    "name": "Arrow",
    "permalink": "arrow",
    "url": "https://www.episodate.com/tv-show/arrow",
    "description": "Arrow is an American television series ... <b>...</b>",
    "description_source": "http://en.wikipedia.org/wiki/Arrow_%28TV_series%29",
    "start_date": "2012-10-10",
    "end_date": null,
    "country": "US",
    "status": "Ended",
    "runtime": 60,
    "network": "The CW",
    "youtube_link": null,
    "image_path": "https://static.episodate.com/images/tv-show/full/29560.jpg",
    "image_thumbnail_path": "https://static.episodate.com/images/tv-show/thumbnail/29560.jpg",
    "rating": "9.1052",
    "rating_count": 656,
    "countdown": null,
    "genres": ["Drama", "Action", "Science-Fiction"],
    "pictures": ["https://static.episodate.com/images/episode/29560-242.jpg"],
    "episodes": [
      { "season": 1, "episode": 1, "name": "Pilot", "air_date": "2012-10-11 00:00:00" }
    ]
  }
}
```

| Champ | Type relevé | Remarques |
|---|---|---|
| `description` | texte | **contient du HTML** (`<b>`, `<i>`, `<br>`) |
| `description_source`, `youtube_link` | texte ou **null** | `youtube_link` quasiment toujours null |
| `runtime` | nombre | minutes par épisode |
| `rating` | **texte ou nombre** | `"9.1052"` en général, mais `0` (nombre) pour une série non notée |
| `rating_count` | nombre | |
| `image_path` | texte | affiche 332 × 500 px |
| `countdown` | objet ou **null** | même structure qu'un épisode : `{season, episode, name, air_date}` |
| `genres` | tableau de textes | |
| `pictures` | tableau d'URL | images 275 × 180 px |
| `episodes` | tableau | `season` et `episode` : nombres ; `air_date` : texte `yyyy-MM-dd HH:mm:ss` en **GMT** |

Pièges relevés :
- **Série introuvable** (`show-details?q=inexistant`) : l'API répond `{"tvShow": []}`, un
  **tableau vide au lieu d'un objet**. Gson échouerait : un `JsonDeserializer` dédié
  (`ShowDetailsResponseDeserializer`) transforme ce cas en `tvShow = null`, puis le Repository en
  erreur « série introuvable ».
- `rating` change de type selon la série : il est déclaré `String?` (Gson convertit un nombre en
  texte) puis converti en nombre pour l'affichage.
- Les dates de diffusion sont en GMT : le prochain épisode est affiché dans le fuseau du téléphone.

## Choix de modélisation

Gson ignore la nullabilité Kotlin : un champ absent du JSON devient `null` même s'il est déclaré
non nullable, ce qui provoque un crash plus loin. Tous les champs (sauf `id`) sont donc déclarés
nullables, et l'interface gère les valeurs manquantes. Ces cas sont vérifiés par les tests
unitaires `JsonParsingTest`, qui lisent les réponses réelles enregistrées.
