package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import com.fulfilment.application.monolith.warehouses.adapters.database.WarehouseRepository;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.usecases.ArchiveWarehouseUseCase;
import com.fulfilment.application.monolith.warehouses.domain.usecases.CreateWarehouseUseCase;
import com.fulfilment.application.monolith.warehouses.domain.usecases.ReplaceWarehouseUseCase;
import com.warehouse.api.WarehouseResource;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.WebApplicationException;
import java.util.List;

@RequestScoped
public class WarehouseResourceImpl implements WarehouseResource {

  @Inject
  private WarehouseRepository warehouseRepository;

  @Inject
  private CreateWarehouseUseCase createWarehouseUseCase;

  @Inject
  private ArchiveWarehouseUseCase archiveWarehouseUseCase;

  @Inject
  private ReplaceWarehouseUseCase replaceWarehouseUseCase;

  @Override
  public List<com.warehouse.api.beans.Warehouse> listAllWarehousesUnits() {
    return warehouseRepository.getAll()
        .stream()
        .map(this::toWarehouseResponse)
        .toList();
  }

  @Override
  public com.warehouse.api.beans.Warehouse createANewWarehouseUnit(
      @NotNull com.warehouse.api.beans.Warehouse data) {

    Warehouse warehouse = toDomain(data);

    try {
      createWarehouseUseCase.create(warehouse);
    } catch (IllegalArgumentException e) {
      throw new WebApplicationException(e.getMessage(), 400);
    }

    return toWarehouseResponse(warehouse);
  }

  @Override
  public com.warehouse.api.beans.Warehouse getAWarehouseUnitByID(
      String id) {

    Long warehouseId;

    try {
      warehouseId = Long.valueOf(id);
    } catch (NumberFormatException e) {
      throw new WebApplicationException(
          "Invalid warehouse id: " + id, 400);
    }

    Warehouse warehouse =
        warehouseRepository.findById(warehouseId);

    if (warehouse == null || warehouse.archivedAt != null) {
      throw new WebApplicationException(
          "Warehouse with id " + id + " does not exist.",
          404);
    }

    return toWarehouseResponse(warehouse);
  }

  @Override
  public void archiveAWarehouseUnitByID(String id) {

    Long warehouseId;

    try {
      warehouseId = Long.valueOf(id);
    } catch (NumberFormatException e) {
      throw new WebApplicationException(
          "Invalid warehouse id: " + id, 400);
    }

    Warehouse warehouse =
        warehouseRepository.findById(warehouseId);

    if (warehouse == null || warehouse.archivedAt != null) {
      throw new WebApplicationException(
          "Warehouse with id " + id + " does not exist.",
          404);
    }

    archiveWarehouseUseCase.archive(warehouse);
  }

  @Override
  public com.warehouse.api.beans.Warehouse replaceTheCurrentActiveWarehouse(
      String businessUnitCode,
      @NotNull com.warehouse.api.beans.Warehouse data) {

    Warehouse oldWarehouse =
        warehouseRepository.findByBusinessUnitCode(
            businessUnitCode);

    if (oldWarehouse == null) {
      throw new WebApplicationException(
          "Warehouse with business unit code "
              + businessUnitCode
              + " does not exist.",
          404);
    }

    Warehouse newWarehouse = toDomain(data);

    // Replacement must reuse the old BU code
    newWarehouse.businessUnitCode = businessUnitCode;

    try {
      replaceWarehouseUseCase.replace(newWarehouse);
    } catch (IllegalArgumentException e) {
      throw new WebApplicationException(
          e.getMessage(), 400);
    }

    return toWarehouseResponse(newWarehouse);
  }

  private Warehouse toDomain(
      com.warehouse.api.beans.Warehouse data) {

    Warehouse warehouse = new Warehouse();

    warehouse.businessUnitCode =
        data.getBusinessUnitCode();

    warehouse.location =
        data.getLocation();

    warehouse.capacity =
        data.getCapacity();

    warehouse.stock =
        data.getStock();

    return warehouse;
  }

  private com.warehouse.api.beans.Warehouse toWarehouseResponse(
      Warehouse warehouse) {

    var response =
        new com.warehouse.api.beans.Warehouse();

    response.setId(
        warehouse.id == null
            ? null
            : warehouse.id.toString());

    response.setBusinessUnitCode(
        warehouse.businessUnitCode);

    response.setLocation(
        warehouse.location);

    response.setCapacity(
        warehouse.capacity);

    response.setStock(
        warehouse.stock);

    return response;
  }
}