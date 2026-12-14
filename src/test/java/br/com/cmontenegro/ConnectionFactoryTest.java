package br.com.cmontenegro;

import br.com.cmontenegro.dao.jdbc.ConnectionFactory;
import java.sql.Connection;
import org.junit.Assert;
import org.junit.Test;

public class ConnectionFactoryTest {

    @Test
    public void fecharUmaConexaoNaoAfetaAOutraTest() throws Exception {
        Connection primeira = ConnectionFactory.getConnection();
        try (Connection segunda = ConnectionFactory.getConnection()) {
            primeira.close();

            Assert.assertFalse(segunda.isClosed());
        }
    }
}
