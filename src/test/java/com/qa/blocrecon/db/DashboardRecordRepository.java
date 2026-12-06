package com.qa.blocrecon.db;

import com.qa.blocrecon.utils.DatabaseUtil;
import io.qameta.allure.Step;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class DashboardRecordRepository implements AutoCloseable {
    private final DatabaseUtil db;
    private String balanceId;
    private String snapshotId;

    public DashboardRecordRepository(DatabaseUtil db) {
        this.db = db;
    }

    @Step("Get the database current date")
    public LocalDate currentDate() throws SQLException {
        try (PreparedStatement statement = db.conn.prepareStatement("SELECT CURRENT_DATE");
             ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getDate(1).toLocalDate();
        }
    }

    @Step("Insert a cash balance for today: {id}")
    public void insertCashBalance(String id, String batchId) throws SQLException {
        String sql = "INSERT INTO public.br_cbalances_autoRecon " +
                "(closingbalancedate, balance_id, subaccount, account, currency, closingbalance, " +
                "closingbalance_dbcr, balance_created_date, status, side_name, source_batch_id, " +
                "bloc_recon_file_sequence_id, fund) VALUES (CURRENT_DATE, ?, 'autoSub1', 'AUTO1', " +
                "'INR', 3600, 'CR', CURRENT_TIMESTAMP, 'Approved', 'they', ?, ?, 'autoFund1')";
        try (PreparedStatement statement = db.conn.prepareStatement(sql)) {
            statement.setString(1, id);
            statement.setString(2, batchId);
            statement.setString(3, "FILE" + batchId.substring(3) + "_0");
            if (statement.executeUpdate() != 1) throw new SQLException("Cash balance was not inserted");
            balanceId = id;
        }
    }

    @Step("Insert a sign-off for today: {id}")
    public void insertSignOff(String id, String reconName, String reconId) throws SQLException {
        String sql = "INSERT INTO public.st_rec_sign_off " +
                "(recon_name, recon_type, sign_off_type, sign_off_date, created_date, created_by, " +
                "approved_date, approved_by, snapshot_status, snapshot_id, status, recon_id, " +
                "last_modified_date, last_modified_by, fund, error_description, validated_by) " +
                "VALUES (?, 'Cash Recon', 'End Of Day', CURRENT_DATE, CURRENT_TIMESTAMP, " +
                "'teamindia@recon.com', CURRENT_TIMESTAMP, 'murali1@recon.com', 'PROCESSED', ?, " +
                "'Approved', ?, CURRENT_TIMESTAMP, 'murali1@recon.com', 'autoFund1', NULL, NULL)";
        try (PreparedStatement statement = db.conn.prepareStatement(sql)) {
            statement.setString(1, reconName);
            statement.setString(2, id);
            statement.setString(3, reconId);
            if (statement.executeUpdate() != 1) throw new SQLException("Sign-off was not inserted");
            snapshotId = id;
        }
    }

    @Step("Remove the inserted dashboard records")
    @Override
    public void close() throws SQLException {
        SQLException failure = null;
        try {
            delete("DELETE FROM public.br_cbalances_autoRecon WHERE balance_id = ?", balanceId);
        } catch (SQLException e) {
            failure = e;
        }
        try {
            delete("DELETE FROM public.st_rec_sign_off WHERE snapshot_id = ?", snapshotId);
        } catch (SQLException e) {
            if (failure == null) failure = e;
            else failure.addSuppressed(e);
        }
        if (failure != null) throw failure;
    }

    private void delete(String sql, String id) throws SQLException {
        if (id == null) return;
        try (PreparedStatement statement = db.conn.prepareStatement(sql)) {
            statement.setString(1, id);
            statement.executeUpdate();
        }
    }
}