# LeaseLens

**A desktop app that keeps an apartment search in one place.** Add the Boston apartments you are
considering, and LeaseLens looks up what is hard to find by hand: the nearest T stop, how
walkable the street is, recent crime nearby and parks in the area. It then scores every
apartment against what matters to you and lets you compare them side by side.

Built with Java and JavaFX by team StackAttack, [Sreeja Pulaparty](https://github.com/pulapartys)
and Narasimha Reddy Valam, as the final project for INFO 6205, Program Structures and Algorithms.
Every data structure in the app is written from scratch; none come from `java.util`.

**Report:** [docs/LeaseLens-Final-Report.pdf](docs/LeaseLens-Final-Report.pdf), our full project report (23 pages).

## Why we built it

Apartment hunting is messy: ten browser tabs, a notes app and a spreadsheet nobody wants to fill
in. When we asked friends what mattered most in picking an apartment, the answers were rent and
what it includes, getting around, the safety of the neighborhood and what is nearby. Listing
sites are good for browsing but don't let you keep and compare your own shortlist, and nobody
wants to look up transit, walkability and crime by hand for every listing. Free public APIs
cover all of that, so LeaseLens fetches it automatically.

## Features

| Tab | What it does |
|---|---|
| **Dashboard** | Totals by status, average rent, a budget overview and your **Top 3 Picks**, ranked by a weighted score |
| **Apartments** | Add, edit and delete apartments; search by neighborhood, filter by price, sort by rent, bedrooms, walk score or distance to the T; track each one as *New*, *Shortlisted*, *Toured* or *Rejected*; **undo and redo** every change |
| **Nearby places** | Food, shops, services and leisure around an apartment, filtered by category and name and listed closest first, with a search history |
| **Compare** | Two or three apartments side by side, with the better value in green and the worse in red |
| **Map** | Each apartment on a map drawn from OpenStreetMap tiles |
| **Expenses** | Monthly costs by category and the total cost of living in a place |
| **Preferences** | Your budget and how much each factor matters to you, which drives the scores |

When you add an apartment, LeaseLens enriches it automatically:

- **Location:** the address is geocoded to latitude and longitude (OpenStreetMap Nominatim).
- **Transit:** the nearest MBTA bus or subway stop and the distance to it (MBTA V3 API).
- **Walkability:** walk, transit and bike scores from the amenities, shops, parks and bus stops
  within 700 m (OpenStreetMap Overpass API, with backup servers if the main one is busy).
- **Safety:** reported crimes near the address in the last 30 days, broken down by type and
  turned into a 0-100 safety score (Analyze Boston open data).
- **Recreation:** parks and recreation areas within 10 miles (Recreation.gov RIDB API).

Each API call is retried once if it fails, and the app keeps working if one of them is down.

## Data structures

All in [`src/com/leaselens/datastructures/`](src/com/leaselens/datastructures). Each one implements
its own ADT interface (`BagInterface`, `StackInterface`, `QueueInterface`, `DequeInterface`,
`PriorityQueueInterface`, `HashMapInterface`).

| Structure | Implementation | Used for |
|---|---|---|
| **Bag** (`ApartmentBag`) | resizable array that doubles when full | holding every apartment; linear search by ID |
| **Stack** (`UndoRedoStack`) | singly linked list | two stacks for undo and redo of add, delete, edit and status changes |
| **Queue** (`PlaceFilterQueue`) | singly linked list, FIFO | feeding nearby places through the category and name filter |
| **Priority queue** (`PlacePriorityQueue`) | sorted singly linked list | returning the filtered places closest first (`removeMin`) |
| **Deque** (`SearchHistoryDeque`) | doubly linked list | the nearby-places search history, with undo of the last search |
| **Hash map** (`ApartmentHashMap`) | array of buckets with separate chaining | looking up apartments by neighborhood in O(1) on average |
| **Hash map** (`ExpenseHashMap`) | array of buckets with separate chaining | expense categories and their amounts |

## Algorithms

| Algorithm | Where | How |
|---|---|---|
| **Merge sort** (recursive) | `ApartmentSorter` | splits the list in half, sorts each half recursively and merges them; O(n log n). Sorts by rent, bedrooms, walk score or distance to the T through interchangeable `Comparator`s |
| **Bubble sort** | `DashboardTab` | ranks apartments by score, highest first, for the Top 3 Picks |
| **Linear search** | `ApartmentBag` | finds an apartment by its ID |
| **Sorted insertion** | `PlacePriorityQueue` | walks the list to insert each place at its position by distance, so the closest is always at the front |
| **Hashing** | `ApartmentHashMap`, `ExpenseHashMap` | neighborhoods: the sum of the key's character codes modulo the capacity; expenses: a polynomial hash (`31 * h + c`) modulo the capacity |
| **Collision handling** | both hash maps | separate chaining: entries that land in the same bucket form a linked list |
| **Haversine formula** | `HaversineCalculator` | great-circle distance in miles between two latitude/longitude points |
| **Weighted scoring** | `ScoreCalculator` | rent, size, distance to the T, walk score, amenities and safety are each normalized to 0-100 and combined using your preference weights |
| **Safety score** | `CrimeDataService` | `100 / (1 + crimes / 20)`, so fewer crimes nearby means a higher score |
| **Find minimum** | `MBTAService` | the closest stop out of all nearby stops |

## Project structure

```
docs/LeaseLens-Final-Report.pdf   the full project report
src/com/leaselens/
├── app/              Main (entry point) and ApartmentManager (add, edit, undo/redo, API enrichment)
├── api/              one service per API, plus ApiConfig (reads the keys from .env)
├── calculators/      HaversineCalculator, ScoreCalculator
├── datastructures/   the ADT interfaces and their implementations
├── model/            Apartment, NearbyPlace, Action, Status, UserPreferences
└── ui/               JavaFX window and one class per tab
```

## Running it

You need Java 21 or later, the [JavaFX SDK 21](https://gluonhq.com/products/javafx/) and Eclipse.

1. Unzip the JavaFX SDK into `lib/javafx-sdk-21.0.10/` (it is not committed because of its size).
   [Gson](https://github.com/google/gson) 2.13.2, used to read the APIs' JSON, is already in `lib/`.
2. Copy `.env.example` to `.env` and add your own free API keys:
   - `MBTA_API_KEY` from <https://api-v3.mbta.com>
   - `RECREATION_API_KEY` from <https://ridb.recreation.gov>

   The other APIs need no key. The keys can also be set as environment variables, which take
   priority over `.env`.
3. Import the folder into Eclipse as an existing project.
4. Open Run Configurations for `com.leaselens.app.Main` and add these VM arguments:

   ```
   --module-path lib/javafx-sdk-21.0.10/lib
   --add-modules javafx.controls,javafx.fxml,javafx.web
   --enable-native-access=javafx.graphics
   ```

5. Run. Add an apartment first, then select it to see its transit, crime and map details. The
   address and zip code have to be real for the map and the APIs to find it, and the APIs can
   take a few seconds to answer.

## Built with

Java, JavaFX, Gson, Eclipse, and the MBTA V3, OpenStreetMap (Nominatim, Overpass and map tiles),
Analyze Boston and Recreation.gov APIs.
