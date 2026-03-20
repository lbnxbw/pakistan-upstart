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
public class updateGiaoGiaoQo {
    private List<PUserWallet> easypaisaArr;
    private List<PUserWallet> jazzcashArr;
}
