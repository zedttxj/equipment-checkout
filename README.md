# Equipment Checkout (OpCom) — Milestone 4

A Java Swing desktop application for managing equipment and reserving it. It follows the MVC pattern. **New in Milestone 4:** data is now saved to disk, so equipment and reservations survive restarts.

## What's New in Milestone 4

- **`PersistentItemRepository`** is now the repository `Main` uses. It saves equipment, reservations and the next ID counter to `data/equipment_store.dat` using Java serialization.
- Saves are written to a temporary file and then moved into place (atomically where the file system supports it), which reduces the risk of a half-written data file.
- `Item` and `Reservation` are now `Serializable`.
- `InMemoryItemRepository` is still in the project and can be swapped back in `Main` (the lines are commented out).
- `data/` and `*.zip` were added to `.gitignore`, so your data file is not committed.

## Features

**Equipment Management window** (`ItemView`)
- Create, update and delete equipment (name and description).
- Click a table row to load it into the form for editing.
- Deleting asks for confirmation.
- A status bar shows the result of each action. Empty names are rejected.

**Asset Reservation System window** (`ReservationView`) with three tabs:
- **Available Equipment**: lists items that are not currently reserved. You can reserve the selected item or clear the selection.
- **My Reservations**: lists active reservations, which are the ones with no end date. "Return Selected Item" sets the end date to now.
- **Past Reservations**: lists returned reservations.
- A custom-drawn **timeline** (`CustomTimelinePanel`) shows all reservations. Clicking a bar shows that reservation's ID and purpose.

The two windows are linked: when you add, delete or reserve an item in one window, the other refreshes automatically.

## Requirements

- JDK 25 or newer (the project compiles with `--release 25`)

## Build and Run

Run these from the **repository root**, the folder that contains `OpComEquipmentCheckout/`. Run from the same folder each time, because the data file is stored relative to the working directory.

**Compile**

```bash
javac --release 25 \
  OpComEquipmentCheckout/Main.java \
  OpComEquipmentCheckout/model/*.java \
  OpComEquipmentCheckout/view/*.java \
  OpComEquipmentCheckout/controller/*.java
```

On Windows PowerShell, use backslashes in the paths, or run the command in Git Bash.

**Run**

```bash
java OpComEquipmentCheckout.Main
```

Two windows open: Equipment Management and Asset Reservation System.

## Data Storage

- Data is stored in `data/equipment_store.dat`, relative to the folder you launch the app from. The `data/` folder is created on the first save.
- On first launch (no file yet) the app starts empty.
- To reset the app, close it and delete `data/equipment_store.dat`.
- If the file is corrupted or in an unexpected format, the app throws an error on startup instead of silently discarding the data. Delete the file to start fresh.
- Because the file uses Java serialization, changing the fields of `Item` or `Reservation` can make an existing data file unreadable.

## Project Structure

```
OpComEquipmentCheckout/
├── Main.java                         # Entry point: creates the repo, views and controllers, and wires them together
├── model/
│   ├── Item.java                     # Equipment (id, name, description) with name validation; Serializable
│   ├── Reservation.java              # Reservation (id, userId, equipmentId, start/end date, type, description); Serializable
│   ├── ItemRepository.java           # Repository interface
│   ├── InMemoryItemRepository.java   # In-memory implementation (not persisted)
│   └── PersistentItemRepository.java # File-backed implementation used by Main
├── view/
│   ├── ItemView.java                 # Equipment CRUD window
│   ├── ReservationView.java          # Tabbed reservation window
│   ├── CustomTimelinePanel.java      # Custom-painted reservation timeline
│   ├── AssetManagementView.java      # Asset management screen (see Known Limitations)
│   └── *TableModel.java              # Swing table models for each table
└── controller/
    ├── ItemController.java           # Equipment CRUD logic
    ├── ReservationController.java    # Reserve / return / timeline click logic
    └── AssetController.java          # Search and add logic for AssetManagementView (see Known Limitations)
```

## Architecture

- **Model**: `Item` and `Reservation` are plain data classes. Controllers and views depend on the `ItemRepository` interface, which is how the persistent and in-memory stores are interchangeable.
- **View**: Swing `JFrame`s and table models. They hold no business logic.
- **Controller**: Listens to view events, calls the repository and refreshes the views. `Main` connects the controllers through `setOnMutate(...)` callbacks. Each controller has an `isUpdating` guard flag so the two refreshing each other doesn't loop forever.

## Known Limitations

- **Returns may not be saved right away.** `ReservationController` marks a reservation as returned by setting its end date, but doesn't call the repository to save. The return is written to disk the next time anything else is saved (creating, editing or deleting equipment, or making a reservation). If you return an item and then close the app without doing any of those, the return is lost.
- **Single hard-coded user.** Every reservation is created with `userId = 1`, with type `"Standard"` and the description `"Reserved via UI"`.
- **Reservation IDs** are generated from the system clock, so they are not guaranteed to be unique.
- **`AssetManagementView` / `AssetController` are not launched from `Main`.** The add handler in `AssetController` doesn't save anything yet, and the calendar view is a placeholder.
- No conflict checks or future-dated reservations. Reserving simply marks an item as unavailable until it is returned.
- The data file is not encrypted or versioned, and the app doesn't support multiple users or running multiple copies at once.

## Notes

- The `.gitignore` excludes `.env` files, compiled `*.class` files, `*.zip` files and the `data/` folder.
