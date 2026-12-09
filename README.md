# Equipment Checkout (OpCom) — Milestone 3

A Java Swing desktop application for managing equipment and reserving it. It follows the MVC pattern and keeps all data in memory, so nothing is saved after you close the app.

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

Run these from the **repository root**, the folder that contains `OpComEquipmentCheckout/`.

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

## Project Structure

```
OpComEquipmentCheckout/
├── Main.java                         # Entry point: creates the repo, views and controllers, and wires them together
├── model/
│   ├── Item.java                     # Equipment (id, name, description) with name validation
│   ├── Reservation.java              # Reservation (id, userId, equipmentId, start/end date, type, description)
│   ├── ItemRepository.java           # Repository interface
│   └── InMemoryItemRepository.java   # In-memory implementation (lists)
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

- **Model**: `Item` and `Reservation` are plain data classes. Controllers and views depend on the `ItemRepository` interface, so the in-memory store can later be replaced with a database or file-backed implementation without changing them.
- **View**: Swing `JFrame`s and table models. They hold no business logic.
- **Controller**: Listens to view events, calls the repository and refreshes the views. `Main` connects the controllers through `setOnMutate(...)` callbacks. Each controller has an `isUpdating` guard flag so the two refreshing each other doesn't loop forever.

## Known Limitations

- **No persistence.** All data is lost when the app closes, and the app starts empty.
- **Single hard-coded user.** Every reservation is created with `userId = 1`, with type `"Standard"` and the description `"Reserved via UI"`.
- **Reservation IDs** are generated from the system clock, so they are not guaranteed to be unique.
- **`AssetManagementView` / `AssetController` are not launched from `Main`.** The add handler in `AssetController` doesn't save anything yet (the `repository.save(...)` call is commented out), and the calendar view is a placeholder.
- Reservations have no conflict checks or future-dated start times. Reserving simply marks an item as unavailable until it is returned.

## Notes

- The `.gitignore` excludes `.env` files and compiled `*.class` files.
