package OpComEquipmentCheckout.model;

import java.io.EOFException;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

public class PersistentItemRepository implements ItemRepository {
  private static final Path DEFAULT_STORAGE_PATH = Paths.get("data", "equipment_store.dat");

  private final Path storagePath;
  private final List<Item> items = new ArrayList<>();
  private final List<Reservation> reservations = new ArrayList<>();
  private int nextId = 1;

  private static class StoreSnapshot implements Serializable {
    private static final long serialVersionUID = 1L;
    final int nextId;
    final List<Item> items;
    final List<Reservation> reservations;

    StoreSnapshot(int nextId, List<Item> items, List<Reservation> reservations) {
      this.nextId = nextId;
      this.items = items;
      this.reservations = reservations;
    }
  }

  public PersistentItemRepository() {
    this(DEFAULT_STORAGE_PATH);
  }

  public PersistentItemRepository(Path storagePath) {
    this.storagePath = storagePath;
    loadFromDisk();
  }

  private void loadFromDisk() {
    if (!Files.exists(storagePath)) {
      items.clear();
      reservations.clear();
      nextId = 1;
      return;
    }

    try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(storagePath.toFile()))) {
      Object raw = in.readObject();
      if (!(raw instanceof StoreSnapshot snapshot)) {
        throw new IllegalStateException("Unexpected data format in " + storagePath);
      }
      items.clear();
      reservations.clear();
      if (snapshot.items != null) {
        items.addAll(snapshot.items);
      }
      if (snapshot.reservations != null) {
        reservations.addAll(snapshot.reservations);
      }
      int maxExistingId = items.stream().mapToInt(Item::getId).max().orElse(0);
      nextId = Math.max(snapshot.nextId, maxExistingId + 1);
    } catch (EOFException e) {
      throw new IllegalStateException("Corrupted or truncated data file: " + storagePath, e);
    } catch (IOException | ClassNotFoundException e) {
      throw new IllegalStateException("Failed to load persisted data from " + storagePath, e);
    }
  }

  private void saveToDisk() {
    try {
      Path parent = storagePath.getParent();
      if (parent != null) {
        Files.createDirectories(parent);
      }

      Path tempFile = Files.createTempFile(
          parent != null ? parent : Paths.get("."),
          storagePath.getFileName().toString(),
          ".tmp");

      try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(tempFile.toFile()))) {
        out.writeObject(new StoreSnapshot(nextId, new ArrayList<>(items), new ArrayList<>(reservations)));
      }

      try {
        Files.move(tempFile, storagePath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
      } catch (IOException atomicNotSupported) {
        Files.move(tempFile, storagePath, StandardCopyOption.REPLACE_EXISTING);
      }
    } catch (IOException e) {
      throw new IllegalStateException("Failed to persist data to " + storagePath, e);
    }
  }

  @Override
  public List<Reservation> findAllReservations() {
    return new ArrayList<>(reservations);
  }

  @Override
  public void addReservation(Reservation reservation) {
    reservations.add(reservation);
    saveToDisk();
  }

  @Override
  public List<Item> findAll() {
    return new ArrayList<>(items);
  }

  @Override
  public List<Item> findAvailable() {
    List<Integer> activeReservedIds = reservations.stream()
        .filter(r -> r.getEndDate() == null)
        .map(Reservation::getEquipmentId)
        .toList();

    return items.stream()
        .filter(item -> !activeReservedIds.contains(item.getId()))
        .toList();
  }

  @Override
  public List<Reservation> findActiveReservations() {
    return reservations.stream()
        .filter(r -> r.getEndDate() == null)
        .toList();
  }

  @Override
  public List<Reservation> findPastReservations() {
    return reservations.stream()
        .filter(r -> r.getEndDate() != null)
        .toList();
  }

  @Override
  public Item findById(int id) {
    return items.stream().filter(i -> i.getId() == id).findFirst().orElse(null);
  }

  @Override
  public Item save(Item item) {
    if (item.getId() == 0) {
      item.setId(nextId++);
      items.add(item);
    } else {
      items.removeIf(i -> i.getId() == item.getId());
      items.add(item);
    }
    saveToDisk();
    return item;
  }

  @Override
  public void deleteById(int id) {
    items.removeIf(i -> i.getId() == id);
    saveToDisk();
  }
}
