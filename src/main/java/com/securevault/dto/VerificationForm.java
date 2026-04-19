package com.securevault.dto;

import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
public class VerificationForm {

    private String lookupType;

    private String lookupValue;

    private MultipartFile certificateFile;
}
