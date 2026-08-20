package com.fulfilment.application.monolith.warehouses.adapters.database;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
public class WarehouseRepository
    implements WarehouseStore, PanacheRepository<DbWarehouse> {
      

  @Override
  public List<Warehouse> getAll() {
    return this.listAll().stream()
        .filter(warehouse -> warehouse.archivedAt == null)
        .map(DbWarehouse::toWarehouse)
        .toList();
  }
  

  @Override
  @Transactional
  public void create(Warehouse warehouse) {
    DbWarehouse dbWarehouse = new DbWarehouse();

    dbWarehouse.businessUnitCode = warehouse.businessUnitCode;
    dbWarehouse.location = warehouse.location;
    dbWarehouse.capacity = warehouse.capacity;
    dbWarehouse.stock = warehouse.stock;
    dbWarehouse.createdAt = warehouse.createdAt;
    dbWarehouse.archivedAt = warehouse.archivedAt;

    persist(dbWarehouse);
  }

  @Override
  @Transactional
  public void update(Warehouse warehouse) {

    DbWarehouse dbWarehouse =
        find("businessUnitCode", warehouse.businessUnitCode)
            .firstResult();

    if (dbWarehouse == null) {
      return;
    }

    dbWarehouse.location = warehouse.location;
    dbWarehouse.capacity = warehouse.capacity;
    dbWarehouse.stock = warehouse.stock;
    dbWarehouse.createdAt = warehouse.createdAt;
    dbWarehouse.archivedAt = warehouse.archivedAt;
  }

  @Override
  @Transactional
  public void remove(Warehouse warehouse) {

    DbWarehouse dbWarehouse =
        find("businessUnitCode", warehouse.businessUnitCode)
            .firstResult();

    if (dbWarehouse != null) {
      delete(dbWarehouse);
    }
  }
  

  @Override
  public Warehouse findByBusinessUnitCode(String buCode) {

    DbWarehouse dbWarehouse =
        find("businessUnitCode = ?1 and archivedAt is null", buCode)
            .firstResult();

    if (dbWarehouse == null) {
      return null;
    }

    return dbWarehouse.toWarehouse();
  }
  public Warehouse findById(Long id) {

  DbWarehouse dbWarehouse = findByIdOptional(id).orElse(null);

  if (dbWarehouse == null) {
    return null;
  }

  return dbWarehouse.toWarehouse();
}
  
  
}
