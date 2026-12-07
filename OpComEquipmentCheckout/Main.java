package OpComEquipmentCheckout;

import javax.swing.SwingUtilities;
import java.util.ArrayList;
import OpComEquipmentCheckout.model.ItemRepository;
// import OpComEquipmentCheckout.model.InMemoryItemRepository;
import OpComEquipmentCheckout.model.PersistentItemRepository;
import OpComEquipmentCheckout.view.ItemView;
import OpComEquipmentCheckout.view.ReservationView;
import OpComEquipmentCheckout.controller.ItemController;
import OpComEquipmentCheckout.controller.ReservationController;

public class Main {
  public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
      // ItemRepository repo = new InMemoryItemRepository();
      ItemRepository repo = new PersistentItemRepository();

      // 1. Initialize Views
      ItemView itemView = new ItemView(repo.findAll());
      ReservationView reservationView = new ReservationView(
          repo.findAvailable(),
          repo.findActiveReservations(),
          repo.findPastReservations());

      // 2. Initialize Controllers
      ItemController itemController = new ItemController(repo, itemView);
      ReservationController reservationController = new ReservationController(repo, reservationView);

      // 3. Cross-wire them so mutations in one window automatically refresh the other
      itemController.setOnMutate(() -> reservationController.refreshData());
      reservationController.setOnMutate(() -> itemController.refreshTable());

      // 4. Show Windows
      itemView.setVisible(true);
      reservationView.setVisible(true);
    });
  }
}
