package com.pakistan.loan.model;

import lombok.Data;

@Data
public class VersionData {
    private Boolean needUpdate;
    private Boolean forceUpdate;
    private String latestVersionNum;
    private Integer latestVersionName;
    private String downloadUrl;
    private String releaseNote;
}
