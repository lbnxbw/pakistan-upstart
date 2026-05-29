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
public class GetIsEditUserInfoData {
    private int status; // 4 手机价格8000以下 3 有贷款 状态被拒绝 2  没有订单 状态被拒绝 1 订单为空 状态没有被拒绝 0 没填过
}