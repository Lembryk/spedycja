package pl.uczelnia.freight.dto;

public class OrderRequestDTO {
    private String nip;
    private Double price;

    public OrderRequestDTO() {
    }

    public String getNip() {
        return nip;
    }

    public void setNip(String nip) {
        this.nip = nip;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }
}
