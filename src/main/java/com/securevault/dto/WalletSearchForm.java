package com.securevault.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WalletSearchForm {

    private String keyword;
    private String institution;
    private Integer year;
    private String status;
}
