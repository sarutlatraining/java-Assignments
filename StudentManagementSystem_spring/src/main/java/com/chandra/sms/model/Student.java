package com.chandra.sms.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class Student {

    public static final int MAX_TOTAL = 300;

    @NotNull(message = "Student ID is required")
    @Min(value = 1, message = "Student ID must be a positive number")
    private Integer stdid;

    @NotBlank(message = "Name is required")
    @Size(max = 40, message = "Name can have at most 40 characters")
    @Pattern(regexp = "[A-Za-z. ]*", message = "Name can contain only letters, spaces and dots")
    private String stdname;

    @NotNull(message = "Mobile number is required")
    @Min(value = 1_000_000_000L, message = "Mobile number must have 10 digits")
    @Max(value = 9_999_999_999L, message = "Mobile number must have 10 digits")
    private Long stdmobileno;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    @Size(max = 50, message = "Email can have at most 50 characters")
    private String stdemailid;

    @NotNull(message = "M1 marks are required")
    @Min(value = 0, message = "M1 marks must be between 0 and 100")
    @Max(value = 100, message = "M1 marks must be between 0 and 100")
    private Integer stdm1marks;

    @NotNull(message = "M2 marks are required")
    @Min(value = 0, message = "M2 marks must be between 0 and 100")
    @Max(value = 100, message = "M2 marks must be between 0 and 100")
    private Integer stdm2marks;

    @NotNull(message = "M3 marks are required")
    @Min(value = 0, message = "M3 marks must be between 0 and 100")
    @Max(value = 100, message = "M3 marks must be between 0 and 100")
    private Integer stdm3marks;

    public Student() {
    }

    public Student(Integer stdid, String stdname, Long stdmobileno, String stdemailid,
                   Integer stdm1marks, Integer stdm2marks, Integer stdm3marks) {
        this.stdid = stdid;
        this.stdname = stdname;
        this.stdmobileno = stdmobileno;
        this.stdemailid = stdemailid;
        this.stdm1marks = stdm1marks;
        this.stdm2marks = stdm2marks;
        this.stdm3marks = stdm3marks;
    }

    public int getStdtotalmarks() {
        return value(stdm1marks) + value(stdm2marks) + value(stdm3marks);
    }

    public double getStdpercentage() {
        return Math.round(getStdtotalmarks() * 10000.0 / MAX_TOTAL) / 100.0;
    }

    public char getStdgrade() {
        double per = getStdpercentage();
        if (per > 75) {
            return 'A';
        } else if (per > 65) {
            return 'B';
        } else if (per > 55) {
            return 'C';
        } else if (per > 45) {
            return 'D';
        } else if (per > 35) {
            return 'E';
        }
        return 'F';
    }

    private static int value(Integer marks) {
        return marks == null ? 0 : marks;
    }

    public Integer getStdid() {
        return stdid;
    }

    public void setStdid(Integer stdid) {
        this.stdid = stdid;
    }

    public String getStdname() {
        return stdname;
    }

    public void setStdname(String stdname) {
        this.stdname = stdname == null ? null : stdname.trim();
    }

    public Long getStdmobileno() {
        return stdmobileno;
    }

    public void setStdmobileno(Long stdmobileno) {
        this.stdmobileno = stdmobileno;
    }

    public String getStdemailid() {
        return stdemailid;
    }

    public void setStdemailid(String stdemailid) {
        this.stdemailid = stdemailid == null ? null : stdemailid.trim();
    }

    public Integer getStdm1marks() {
        return stdm1marks;
    }

    public void setStdm1marks(Integer stdm1marks) {
        this.stdm1marks = stdm1marks;
    }

    public Integer getStdm2marks() {
        return stdm2marks;
    }

    public void setStdm2marks(Integer stdm2marks) {
        this.stdm2marks = stdm2marks;
    }

    public Integer getStdm3marks() {
        return stdm3marks;
    }

    public void setStdm3marks(Integer stdm3marks) {
        this.stdm3marks = stdm3marks;
    }

    @Override
    public String toString() {
        return "Student [stdid=" + stdid + ", stdname=" + stdname + ", total=" + getStdtotalmarks()
                + ", percentage=" + getStdpercentage() + ", grade=" + getStdgrade() + "]";
    }
}
