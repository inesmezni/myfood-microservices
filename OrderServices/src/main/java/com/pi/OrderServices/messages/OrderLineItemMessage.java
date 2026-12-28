package com.pi.OrderServices.messages;

@SuppressWarnings("unused")
// Une ligne de commande telle qu'elle circule dans Kafka
public class OrderLineItemMessage {

    private Long idMenu;
    private Integer quantite;

    public OrderLineItemMessage() {}

    public OrderLineItemMessage(Long idMenu, Integer quantite) {
        this.idMenu = idMenu;
        this.quantite = quantite;
    }

    public Long getIdMenu() { return idMenu; }
    public void setIdMenu(Long idMenu) { this.idMenu = idMenu; }

    public Integer getQuantite() { return quantite; }
    public void setQuantite(Integer quantite) { this.quantite = quantite; }
}
