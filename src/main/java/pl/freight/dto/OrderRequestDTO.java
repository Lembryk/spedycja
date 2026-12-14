package pl.freight.dto;

import java.math.BigDecimal;

public class OrderRequestDTO {
    private String nip;
    private BigDecimal price;

    public OrderRequestDTO() {
    }

    public String getNip() {
        return nip;
    }

    public void setNip(String nip) {
        this.nip = nip;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }
}
