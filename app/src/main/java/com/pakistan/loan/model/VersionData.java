package com.pakistan.loan.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VersionData {
    private Boolean needUpdate;
    private Boolean forceUpdate;
    private Integer latestVersionNum;
    private String latestVersionName;
    private String downloadUrl;
    private String releaseNote;
}
