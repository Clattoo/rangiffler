package guru.qa.rangiffler.jupiter.extension;

import guru.qa.rangiffler.data.tpl.Connections;

public class DatabaseExtension implements SuiteExtension {

    @Override
    public void afterSuite() {
        Connections.closeAllConnections();
    }
}