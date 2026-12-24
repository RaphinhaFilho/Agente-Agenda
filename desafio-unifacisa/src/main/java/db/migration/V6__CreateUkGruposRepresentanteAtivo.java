package db.migration;

import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.sql.Statement;

public class V6__CreateUkGruposRepresentanteAtivo extends BaseJavaMigration {

    @Override
    public void migrate(Context context) throws Exception {
        String produto = context.getConnection().getMetaData().getDatabaseProductName();
        if (!"PostgreSQL".equalsIgnoreCase(produto)) {
            return;
        }
        try (Statement statement = context.getConnection().createStatement()) {
            statement.execute("""
                    CREATE UNIQUE INDEX uk_grupos_representante_ativo
                    ON grupos (representante_id)
                    WHERE ativo = TRUE
                    """);
        }
    }
}
