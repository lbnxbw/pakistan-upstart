package com.pakistan.loan.model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OpeninStallQo {
    private String fbclid;
    private String sessionId;
    private String channel;
    private String currency;
}
