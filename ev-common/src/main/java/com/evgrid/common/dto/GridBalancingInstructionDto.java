package com.evgrid.common.dto;

import com.evgrid.common.model.enums.GridZoneStatus;
import com.evgrid.common.model.enums.LoadBalancingStrategy;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class GridBalancingInstructionDto {
    private String zoneId;
    private Instant calculatedAt;
    private GridZoneStatus gridStatus;
    private LoadBalancingStrategy strategy;
    private double availableEvCapacityKw;
    private double requestedTotalEvKw;
    private double allocatedTotalEvKw;
    private double curtailmentRatio;
    private List<LoadAllocationDto> allocations = new ArrayList<>();
    private String dispatchMessage;

    public GridBalancingInstructionDto() {
        this.calculatedAt = Instant.now();
    }

    public String getZoneId() { return zoneId; }
    public void setZoneId(String zoneId) { this.zoneId = zoneId; }

    public Instant getCalculatedAt() { return calculatedAt; }
    public void setCalculatedAt(Instant calculatedAt) { this.calculatedAt = calculatedAt; }

    public GridZoneStatus getGridStatus() { return gridStatus; }
    public void setGridStatus(GridZoneStatus gridStatus) { this.gridStatus = gridStatus; }

    public LoadBalancingStrategy getStrategy() { return strategy; }
    public void setStrategy(LoadBalancingStrategy strategy) { this.strategy = strategy; }

    public double getAvailableEvCapacityKw() { return availableEvCapacityKw; }
    public void setAvailableEvCapacityKw(double availableEvCapacityKw) { this.availableEvCapacityKw = availableEvCapacityKw; }

    public double getRequestedTotalEvKw() { return requestedTotalEvKw; }
    public void setRequestedTotalEvKw(double requestedTotalEvKw) { this.requestedTotalEvKw = requestedTotalEvKw; }

    public double getAllocatedTotalEvKw() { return allocatedTotalEvKw; }
    public void setAllocatedTotalEvKw(double allocatedTotalEvKw) { this.allocatedTotalEvKw = allocatedTotalEvKw; }

    public double getCurtailmentRatio() { return curtailmentRatio; }
    public void setCurtailmentRatio(double curtailmentRatio) { this.curtailmentRatio = curtailmentRatio; }

    public List<LoadAllocationDto> getAllocations() { return allocations; }
    public void setAllocations(List<LoadAllocationDto> allocations) { this.allocations = allocations; }

    public String getDispatchMessage() { return dispatchMessage; }
    public void setDispatchMessage(String dispatchMessage) { this.dispatchMessage = dispatchMessage; }
}
