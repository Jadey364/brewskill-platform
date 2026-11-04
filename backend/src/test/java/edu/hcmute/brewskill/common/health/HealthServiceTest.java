package edu.hcmute.brewskill.common.health;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import edu.hcmute.brewskill.common.health.service.impl.HealthServiceImpl;
import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;

class HealthServiceTest {
    @Test
    void validConnectionIsClosedAfterReadinessCheck() throws Exception {
        DataSource source = mock(DataSource.class);
        Connection connection = mock(Connection.class);
        when(source.getConnection()).thenReturn(connection);
        when(connection.isValid(2)).thenReturn(true);
        assertThat(new HealthServiceImpl(source).isReady()).isTrue();
        verify(connection).close();
    }

    @Test
    void databaseFailureIsNotReportedAsHealthy() throws Exception {
        DataSource source = mock(DataSource.class);
        when(source.getConnection()).thenThrow(new SQLException("private connection details"));
        assertThat(new HealthServiceImpl(source).isReady()).isFalse();
    }
}
