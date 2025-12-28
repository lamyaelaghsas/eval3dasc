package model.dao;

import database.DatabaseConnection;
import model.entity.Report;
import model.viewmodel.ReportSearchVM;

import java.sql.*;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ReportDAO
{
    private static ReportDAO instance = null;
    private final DatabaseConnection connectDB;
    private final ArrayList<Report> reports;

    private ReportDAO()
    {
        connectDB = DatabaseConnection.getInstance();
        reports = new ArrayList<>();
    }

    public static synchronized ReportDAO getInstance()
    {
        if (instance == null)
        {
            instance = new ReportDAO();
        }
        return instance;
    }

    public synchronized ArrayList<Report> getList()
    {
        return reports;
    }

    public synchronized Report getById(Integer id)
    {
        for (Report r : reports)
        {
            if (r.getId().equals(id))
            {
                return r;
            }
        }
        return null;
    }

    public synchronized ArrayList<Report> load()
    {
        return this.load(null);
    }

    public synchronized ArrayList<Report> load(ReportSearchVM rsvm)
    {
        ArrayList<Report> result = new ArrayList<>();

        try
        {
            String sql = "SELECT r.id, r.doctor_id, r.patient_id, r.date_report, r.report_text " +
                    "FROM reports r " +
                    "LEFT JOIN patients p ON r.patient_id = p.id ";

            if (rsvm != null)
            {
                String where = " WHERE 1=1 ";

                if (rsvm.getId() != null)
                {
                    where += "AND r.id = ? ";
                }
                if (rsvm.getDoctorId() != null)
                {
                    where += "AND r.doctor_id = ? ";
                }
                if (rsvm.getPatientId() != null)
                {
                    where += "AND r.patient_id = ? ";
                }
                if (rsvm.getDateMin() != null)
                {
                    where += "AND r.date_report >= ? ";
                }
                if (rsvm.getDateMax() != null)
                {
                    where += "AND r.date_report <= ? ";
                }
                if (rsvm.getPatientLastName() != null && rsvm.getPatientLastName().length() > 0)
                {
                    where += "AND LOWER(p.last_name) LIKE ? ";
                }
                if (rsvm.getPatientFirstName() != null && rsvm.getPatientFirstName().length() > 0)
                {
                    where += "AND LOWER(p.first_name) LIKE ? ";
                }

                sql += where + " ORDER BY r.date_report DESC";
            }

            PreparedStatement stmt = connectDB.getConn().prepareStatement(sql);

            if (rsvm != null)
            {
                int paramNumber = 1;
                if (rsvm.getId() != null)
                {
                    stmt.setInt(paramNumber++, rsvm.getId());
                }
                if (rsvm.getDoctorId() != null)
                {
                    stmt.setInt(paramNumber++, rsvm.getDoctorId());
                }
                if (rsvm.getPatientId() != null)
                {
                    stmt.setInt(paramNumber++, rsvm.getPatientId());
                }
                if (rsvm.getDateMin() != null)
                {
                    stmt.setDate(paramNumber++, rsvm.getDateMin());
                }
                if (rsvm.getDateMax() != null)
                {
                    stmt.setDate(paramNumber++, rsvm.getDateMax());
                }
                if (rsvm.getPatientLastName() != null && rsvm.getPatientLastName().length() > 0)
                {
                    stmt.setString(paramNumber++, "%" + rsvm.getPatientLastName().toLowerCase() + "%");
                }
                if (rsvm.getPatientFirstName() != null && rsvm.getPatientFirstName().length() > 0)
                {
                    stmt.setString(paramNumber++, "%" + rsvm.getPatientFirstName().toLowerCase() + "%");
                }
            }

            ResultSet rs = stmt.executeQuery();

            while (rs.next())
            {
                Integer id = rs.getInt("id");
                Integer doctorId = rs.getInt("doctor_id");
                Integer patientId = rs.getInt("patient_id");
                Date dateReport = rs.getDate("date_report");
                String reportText = rs.getString("report_text");

                Report r = new Report(id, doctorId, patientId, dateReport, reportText);
                result.add(r);
            }

            stmt.close();
            reports.clear();
            reports.addAll(result);
        }
        catch (SQLException e)
        {
            System.err.println("Erreur ReportDAO.load: " + e.getMessage());
            e.printStackTrace();
        }

        return result;
    }

    public synchronized void save(Report report)
    {
        try
        {
            String sql;
            if (report != null) {
                if (report.getId() != null) {
                    sql = "UPDATE reports SET report_text = ?, date_report = ? WHERE id = ?";
                    PreparedStatement stmt = connectDB.getConn().prepareStatement(sql);
                    stmt.setString(1, report.getReportText());
                    stmt.setDate(2, report.getDateReport());
                    stmt.setInt(3, report.getId());

                    stmt.executeUpdate();
                    stmt.close();
                } else {
                    sql = "INSERT INTO reports (doctor_id, patient_id, date_report, report_text) VALUES (?, ?, ?, ?)";
                    PreparedStatement stmt = connectDB.getConn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                    stmt.setInt(1, report.getDoctorId());
                    stmt.setInt(2, report.getPatientId());
                    stmt.setDate(3, report.getDateReport());
                    stmt.setString(4, report.getReportText());

                    stmt.executeUpdate();
                    // Récupération de l'id généré
                    ResultSet rs = stmt.getGeneratedKeys();
                    if (rs.next()) {
                        report.setId(rs.getInt(1));
                    }

                    rs.close();
                    stmt.close();
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    public synchronized void delete(Report entity)
    {
        if (entity != null && entity.getId() != null) {
            this.delete(entity.getId());
        }
    }

    public synchronized void delete(Integer id) {
        if (id != null) {
            try {
                String sql = "DELETE FROM reports WHERE id = ?";
                PreparedStatement stmt = connectDB.getConn().prepareStatement(sql);
                stmt.setInt(1, id);
                stmt.executeUpdate();
                stmt.close();
            } catch (SQLException ex) {
                Logger.getLogger(ReportDAO.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }


    public synchronized boolean verifyDoctorPatientConsultation(Integer doctorId, Integer patientId)
    {
        if (doctorId == null || patientId == null)
            return false;

        try
        {
            String sql = "SELECT COUNT(*) AS nb " +
                    "FROM consultations " +
                    "WHERE doctor_id = ? AND patient_id = ?";

            PreparedStatement stmt = connectDB.getConn().prepareStatement(sql);
            stmt.setInt(1, doctorId);
            stmt.setInt(2, patientId);

            ResultSet rs = stmt.executeQuery();
            int count = 0;
            if (rs.next())
            {
                count = rs.getInt("nb");
            }

            rs.close();
            stmt.close();

            return (count > 0);
        }
        catch (SQLException e)
        {
            e.printStackTrace();
            return false;
        }
    }

}