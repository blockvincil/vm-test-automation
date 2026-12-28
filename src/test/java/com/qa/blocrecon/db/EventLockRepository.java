package com.qa.blocrecon.db;

import com.qa.blocrecon.utils.DatabaseUtil;
import io.qameta.allure.Step;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

public class EventLockRepository {

    private final DatabaseUtil dbUtil;

    public EventLockRepository(DatabaseUtil dbUtil) {
        this.dbUtil = dbUtil;
    }

    @Step("Check and clear the latest event lock for reconciliation {reconName}")
    public void clearLatestEventLockIfNeeded(String reconName) {
        String query = """
            SELECT event_monitor_id, status, active
            FROM st_event_lock
            WHERE recon_name = ?
            ORDER BY start_time DESC
            LIMIT 1
        """;
        String update = """
            UPDATE st_event_lock
            SET active = 'C', status = 'Completed'
            WHERE event_monitor_id = ? AND recon_name = ?
        """;
        try (PreparedStatement select = dbUtil.conn.prepareStatement(query)) {
            select.setString(1, reconName);
            try (ResultSet result = select.executeQuery()) {
                if (result.next() && (!"Completed".equals(result.getString("status"))
                        || "Y".equals(result.getString("active")))) {
                    Object monitorId = result.getObject("event_monitor_id");
                    try (PreparedStatement statement = dbUtil.conn.prepareStatement(update)) {
                        statement.setObject(1, monitorId);
                        statement.setString(2, reconName);
                        if (statement.executeUpdate() != 1) {
                            throw new SQLException("Expected to update one event lock for monitor " + monitorId);
                        }
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to check or clear latest event lock for recon: " + reconName, e);
        }
    }

    /* ======================================================
       DB READ METHODS (NO ASSERTIONS HERE)
       ====================================================== */

    @Step("Capture latest event monitor ID for reconciliation {reconId}")
    public String getLatestEventMonitorId(String reconId) {
        String query = """
            SELECT event_monitor_id
            FROM st_event_lock
            WHERE recon_id = ?
            ORDER BY start_time DESC
            LIMIT 1
        """;
        try (PreparedStatement ps = dbUtil.conn.prepareStatement(query)) {
            ps.setString(1, reconId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("event_monitor_id") : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch latest event monitor ID for reconId: " + reconId, e);
        }
    }

    @Step("Get status of event monitor {monitorId} for reconciliation {reconId}")
    public String getEventStatus(String reconId, String monitorId) {
        String query = """
            SELECT status
            FROM st_event_lock
            WHERE recon_id = ? AND event_monitor_id = ?
        """;
        try (PreparedStatement ps = dbUtil.conn.prepareStatement(query)) {
            ps.setString(1, reconId);
            ps.setObject(2, monitorId, Types.OTHER);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("status") : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch event status for monitor: " + monitorId, e);
        }
    }

    public String getLatestEventStatus(String reconId) {

        String query = """
            SELECT status
            FROM st_event_lock
            WHERE recon_id = ?
            ORDER BY start_time DESC
            LIMIT 1
        """;

        try (PreparedStatement ps =
                     dbUtil.conn.prepareStatement(query)) {

            ps.setString(1, reconId);
            ResultSet rs = ps.executeQuery();

            return rs.next() ? rs.getString("status") : null;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to fetch latest event status for reconId: " + reconId, e);
        }
    }

    public String getLatestErrorDescription(String reconId) {

        String query = """
            SELECT error_description
            FROM st_event_lock
            WHERE recon_id = ?
            ORDER BY start_time DESC
            LIMIT 1
        """;

        try (PreparedStatement ps =
                     dbUtil.conn.prepareStatement(query)) {

            ps.setString(1, reconId);
            ResultSet rs = ps.executeQuery();

            return rs.next() ? rs.getString("error_description") : null;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to fetch error description for reconId: " + reconId, e);
        }
    }
}
