package model.entity;

import java.io.Serializable;
import java.sql.Date;

public class Report implements Serializable
{
    private static final long serialVersionUID = 1L;

    //---------------attributs---------------
    private Integer id;
    private Integer doctorId;
    private Integer patientId;
    private Date dateReport;
    private String reportText;

    //---------------constructeur---------------

    // Constructeur defaut
    public Report()
    {
    }

    // Constructeur init
    public Report(Integer id, Integer doctorId, Integer patientId, Date dateReport, String reportText)
    {
        this.id = id;
        this.doctorId = doctorId;
        this.patientId = patientId;
        this.dateReport = dateReport;
        this.reportText = reportText;
    }


    //---------------accesseurs---------------

    //get
    public Integer getId()
    {
        return id;
    }

    public Integer getDoctorId()
    {
        return doctorId;
    }

    public Integer getPatientId()
    {
        return patientId;
    }

    public Date getDateReport()
    {
        return dateReport;
    }

    public String getReportText()
    {
        return reportText;
    }


    //set
    public void setId(Integer id)
    {
        this.id = id;
    }

    public void setDoctorId(Integer doctorId)
    {
        this.doctorId = doctorId;
    }

    public void setPatientId(Integer patientId)
    {
        this.patientId = patientId;
    }

    public void setDateReport(Date dateReport)
    {
        this.dateReport = dateReport;
    }

    public void setReportText(String reportText)
    {
        this.reportText = reportText;
    }


    //---------------methode---------------

    @Override
    public String toString()
    {
        return "Report[id=" + id +
                ", doctorId=" + doctorId +
                ", patientId=" + patientId +
                ", dateReport=" + dateReport +
                ", reportText=" + reportText + "]";
    }
}