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
    private String latestVersionNum;
    private Integer latestVersionName;
    private String downloadUrl;
    private String releaseNote;
}
