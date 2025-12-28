package model.viewmodel;

import java.io.Serializable;
import java.sql.Date;

public class ReportSearchVM implements Serializable
{
    private static final long serialVersionUID = 1L;
    //---------------attributs---------------
    private Integer id;
    private Integer doctorId;
    private Integer patientId;
    private Date dateMin;
    private Date dateMax;
    private String patientLastName;
    private String patientFirstName;


    //---------------constructeur---------------
    public ReportSearchVM()
    {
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

    public Date getDateMin()
    {
        return dateMin;
    }

    public Date getDateMax()
    {
        return dateMax;
    }

    public String getPatientLastName()
    {
        return patientLastName;
    }

    public String getPatientFirstName()
    {
        return patientFirstName;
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

    public void setDateMin(Date dateMin)
    {
        this.dateMin = dateMin;
    }

    public void setDateMax(Date dateMax)
    {
        this.dateMax = dateMax;
    }

    public void setPatientLastName(String patientLastName)
    {
        this.patientLastName = patientLastName;
    }

    public void setPatientFirstName(String patientFirstName)
    {
        this.patientFirstName = patientFirstName;
    }

}