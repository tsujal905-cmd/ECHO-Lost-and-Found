package com.echo.model;

public class Claim {
    private final int id, itemId, claimantId;
    private final String reason, status;

    public Claim(int id, int itemId, int claimantId, String reason, String status) {
        this.id=id; this.itemId=itemId; this.claimantId=claimantId; this.reason=reason; this.status=status;
    }
    public int getId(){return id;}
    public int getItemId(){return itemId;}
    public int getClaimantId(){return claimantId;}
    public String getReason(){return reason;}
    public String getStatus(){return status;}
}
