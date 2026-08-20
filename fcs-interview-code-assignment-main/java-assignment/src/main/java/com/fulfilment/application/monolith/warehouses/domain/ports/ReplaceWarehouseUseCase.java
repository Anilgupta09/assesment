package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.ReplaceWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.LocalDateTime;

@ApplicationScoped
public class ReplaceWarehouseUseCase
    implements ReplaceWarehouseOperation {

  private final WarehouseStore warehouseStore;

  public ReplaceWarehouseUseCase(WarehouseStore warehouseStore) {
    this.warehouseStore = warehouseStore;
  }

  @Override
  public void replace(Warehouse newWarehouse) {

    Warehouse oldWarehouse =
        warehouseStore.findByBusinessUnitCode(
            newWarehouse.businessUnitCode);

    if (oldWarehouse == null) {
      throw new IllegalArgumentException(
          "Active warehouse with business unit code "
              + newWarehouse.businessUnitCode
              + " does not exist");
    }

    // New capacity must accommodate existing stock
    if (newWarehouse.capacity == null
        || newWarehouse.capacity < oldWarehouse.stock) {

      throw new IllegalArgumentException(
          "New warehouse capacity must accommodate existing stock");
    }

    // Stock must remain the same during replacement
    if (newWarehouse.stock == null
        || !newWarehouse.stock.equals(oldWarehouse.stock)) {

      throw new IllegalArgumentException(
          "New warehouse stock must match existing warehouse stock");
    }

    // Archive old warehouse
    oldWarehouse.archivedAt = LocalDateTime.now();
    warehouseStore.update(oldWarehouse);

    // Create new active warehouse
    newWarehouse.createdAt = LocalDateTime.now();
    newWarehouse.archivedAt = null;

    warehouseStore.create(newWarehouse);
  }
}