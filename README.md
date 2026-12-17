# LeaseLens

A desktop app that keeps an apartment search in one place. Add the apartments you are looking
at in Boston, and LeaseLens fills in what is hard to look up by hand: the nearest T stop,
walkability, nearby parks and recent crime in the area. Then compare them side by side.

Built by team StackAttack, [Sreeja Pulaparty](https://github.com/pulapartys) and Narasimha Reddy
Valam, as the final project for INFO 6205, Program Structures and Algorithms.

## Features

- Track apartments with rent, size, utilities, neighborhood, status and notes
- Nearest MBTA stop and distance, from the MBTA V3 API
- Walkability from nearby amenities, from OpenStreetMap (Overpass)
- Crime data from Boston's open data portal
- Parks and recreation areas from Recreation.gov
- A map of each apartment, side-by-side comparison, an expense tracker and a dashboard that
  ranks your top picks
- Undo and redo

## Data structures and algorithms

Each one is written from scratch in `src/com/leaselens/datastructures/`:

| Structure / algorithm | Used for |
|---|---|
| Bag | storing all apartments |
| Stack (singly linked list) | undo and redo |
| Queue and priority queue (sorted insertion) | filtering nearby places by distance |
| Deque (doubly linked list) | search history |
| Hash map (separate chaining) | fast lookup by neighborhood, expenses |
| Merge sort (recursive) | sorting apartments by rent, bedrooms, walk score, distance to the T |
| Bubble sort | ranking the top 3 apartments on the dashboard |
| Haversine formula | distance between two coordinates |

## Running it

You need Java 21 or later, the [JavaFX SDK 21](https://gluonhq.com/products/javafx/) and Eclipse.

1. Unzip the JavaFX SDK into `lib/javafx-sdk-21.0.10/` (it is not committed because of its size).
2. Copy `.env.example` to `.env` and add your own free API keys:
   - `MBTA_API_KEY` from <https://api-v3.mbta.com>
   - `RECREATION_API_KEY` from <https://ridb.recreation.gov>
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

The keys can also be set as environment variables, which take priority over `.env`.
