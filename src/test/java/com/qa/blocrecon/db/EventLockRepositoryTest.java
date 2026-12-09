package com.qa.blocrecon.db;

import com.qa.blocrecon.utils.DatabaseUtil;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class EventLockRepositoryTest {
    @DataProvider
    public Object[][] lockStates() {
        return new Object[][] {
                {false, null, null, false},
                {true, "Completed", "C", false},
                {true, "Completed", "Y", true},
                {true, "Running", "C", true},
                {true, null, "C", true}
        };
    }

    @Test(dataProvider = "lockStates")
    public void clearsOnlyLocksMatchingTheRequestedCondition(boolean exists, String status, String active, boolean shouldUpdate) {
        List<String> queries = new ArrayList<>();
        List<Object> parameters = new ArrayList<>();
        ResultSet result = proxy(ResultSet.class, (method, args) -> {
            if (method.equals("next")) return exists;
            if (method.equals("getString")) return "status".equals(args[0]) ? status : active;
            if (method.equals("getObject")) return 31526L;
            return null;
        });
        Connection connection = proxy(Connection.class, (method, args) -> {
            if (!method.equals("prepareStatement")) return null;
            String sql = (String) args[0];
            queries.add(sql);
            return proxy(PreparedStatement.class, (statementMethod, statementArgs) -> {
                if (statementMethod.equals("setString") || statementMethod.equals("setObject")) {
                    parameters.add(statementArgs[1]);
                }
                if (statementMethod.equals("executeQuery")) return result;
                if (statementMethod.equals("executeUpdate")) return 1;
                return null;
            });
        });
        DatabaseUtil db = new DatabaseUtil();
        db.conn = connection;
        new EventLockRepository(db).clearLatestEventLockIfNeeded("splitCash1");

        assertEquals(queries.size(), shouldUpdate ? 2 : 1);
        assertTrue(queries.get(0).contains("WHERE recon_name = ?"));
        assertTrue(queries.get(0).contains("ORDER BY start_time DESC"));
        assertEquals(parameters.get(0), "splitCash1");
        if (shouldUpdate) {
            assertTrue(queries.get(1).contains("WHERE event_monitor_id = ? AND recon_name = ?"));
            assertEquals(parameters.get(1), 31526L);
            assertEquals(parameters.get(2), "splitCash1");
        }
    }

    private interface Invocation {
        Object call(String method, Object[] args) throws Throwable;
    }

    private static <T> T proxy(Class<T> type, Invocation invocation) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type},
                (proxy, method, args) -> invocation.call(method.getName(), args)));
    }
}