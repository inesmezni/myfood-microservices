package com.pi.KitchenServices.messages;

// Une ligne de commande telle qu'elle circule dans Kafka (même format que dans Order)
@SuppressWarnings("unused")
public class OrderLineItemMessage {

    private Long idMenu;
    private Integer quantite;

    public OrderLineItemMessage() {}

    public Long getIdMenu() { return idMenu; }
    public void setIdMenu(Long idMenu) { this.idMenu = idMenu; }

    public Integer getQuantite() { return quantite; }
    public void setQuantite(Integer quantite) { this.quantite = quantite; }
}
