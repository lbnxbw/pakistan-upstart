package com.pakistan.loan.model;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateGiaoGiaoQo {
    private List<PUserWallet> easypaisaArr;
    private List<PUserWallet> jazzcashArr;
    private List<PUserWallet> gcashArr;
}
