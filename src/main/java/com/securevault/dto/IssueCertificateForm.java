package com.securevault.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
public class IssueCertificateForm {

    @NotBlank
    private String studentIdentifier;

    @NotBlank
    private String studentName;

    @NotBlank
    private String courseName;

    @NotNull
    @Min(2000)
    @Max(2100)
    private Integer yearOfIssue;

    @NotNull
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate issueDate;

    @NotNull
    private MultipartFile certificateFile;
}
