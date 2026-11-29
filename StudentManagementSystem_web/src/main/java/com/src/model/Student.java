package com.src.model;

import java.io.Serializable;

public class Student implements Serializable, Comparable<Student> {

    private static final long serialVersionUID = 1L;

    private static int stdtotalmarks = 300;

    private int stdid;
    private String stdname;
    private long stdmobileno;
    private String stdemailid;
    private int stdm1marks;
    private int stdm2marks;
    private int stdm3marks;
    private int stdsecuredmarks;
    private double stdpercentage;
    private char stdgrade = 'F';

    public Student() {
    }

    public Student(int stdid, String stdname, long stdmobileno, String stdemailid,
                   int stdm1marks, int stdm2marks, int stdm3marks) {
        this.stdid = stdid;
        this.stdname = stdname;
        this.stdmobileno = stdmobileno;
        this.stdemailid = stdemailid;
        this.stdm1marks = stdm1marks;
        this.stdm2marks = stdm2marks;
        this.stdm3marks = stdm3marks;
        calculateResult();
    }

    private void calculateResult() {
        stdsecuredmarks = calcTotalMarksSecured();
        stdpercentage = calcPercentage(stdsecuredmarks);
        assignGrade(stdpercentage);
    }

    public final int calcTotalMarksSecured() {
        return stdm1marks + stdm2marks + stdm3marks;
    }

    public final double calcPercentage(int sumOfMarks) {
        return Math.round(sumOfMarks * 10000.0 / stdtotalmarks) / 100.0;
    }

    public final void assignGrade(double per) {
        if (per > 75) {
            stdgrade = 'A';
        } else if (per > 65) {
            stdgrade = 'B';
        } else if (per > 55) {
            stdgrade = 'C';
        } else if (per > 45) {
            stdgrade = 'D';
        } else if (per > 35) {
            stdgrade = 'E';
        } else {
            stdgrade = 'F';
        }
    }

    public static int getStdtotalmarks() {
        return stdtotalmarks;
    }

    public int getStdid() {
        return stdid;
    }

    public void setStdid(int stdid) {
        this.stdid = stdid;
    }

    public String getStdname() {
        return stdname;
    }

    public void setStdname(String stdname) {
        this.stdname = stdname;
    }

    public long getStdmobileno() {
        return stdmobileno;
    }

    public void setStdmobileno(long stdmobileno) {
        this.stdmobileno = stdmobileno;
    }

    public String getStdemailid() {
        return stdemailid;
    }

    public void setStdemailid(String stdemailid) {
        this.stdemailid = stdemailid;
    }

    public int getStdm1marks() {
        return stdm1marks;
    }

    public void setStdm1marks(int stdm1marks) {
        this.stdm1marks = stdm1marks;
        calculateResult();
    }

    public int getStdm2marks() {
        return stdm2marks;
    }

    public void setStdm2marks(int stdm2marks) {
        this.stdm2marks = stdm2marks;
        calculateResult();
    }

    public int getStdm3marks() {
        return stdm3marks;
    }

    public void setStdm3marks(int stdm3marks) {
        this.stdm3marks = stdm3marks;
        calculateResult();
    }

    public int getStdsecuredmarks() {
        return stdsecuredmarks;
    }

    public double getStdpercentage() {
        return stdpercentage;
    }

    public char getStdgrade() {
        return stdgrade;
    }

    @Override
    public int compareTo(Student other) {
        return Integer.compare(this.stdid, other.stdid);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Student)) {
            return false;
        }
        return this.stdid == ((Student) obj).stdid;
    }

    @Override
    public int hashCode() {
        return stdid;
    }

    @Override
    public String toString() {
        return "Student [stdid=" + stdid + ", stdname=" + stdname + ", stdmobileno=" + stdmobileno
                + ", stdemailid=" + stdemailid + ", stdm1marks=" + stdm1marks + ", stdm2marks=" + stdm2marks
                + ", stdm3marks=" + stdm3marks + ", stdsecuredmarks=" + stdsecuredmarks
                + ", stdpercentage=" + stdpercentage + ", stdgrade=" + stdgrade + "]";
    }
}
