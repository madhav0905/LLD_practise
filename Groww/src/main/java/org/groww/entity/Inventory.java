package org.groww.entity;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Inventory {
    private String id;
    private String productId;
    private int stockLeft;

    public int getUnitsAvailable() {
        return stockLeft;
    }

    public void setUnitsAvailable(int unitsAvailable) {
        this.stockLeft = unitsAvailable;
    }
}
