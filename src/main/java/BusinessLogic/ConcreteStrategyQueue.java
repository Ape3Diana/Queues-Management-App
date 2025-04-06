package BusinessLogic;

import Model.*;

import java.util.List;

public class ConcreteStrategyQueue implements Strategy {

    @Override
    public void addTask(List<Server> servers, Task t, int maxTasksPerServer) {
        Server selectedServer = null;
        int minQueueSize = Integer.MAX_VALUE;

        for (Server server : servers) {
            int currentQueueSize = server.getTasks().length;

            if (currentQueueSize < minQueueSize && currentQueueSize < maxTasksPerServer) {
                minQueueSize = currentQueueSize;
                selectedServer = server;
            }
        }

        if (selectedServer != null)
            selectedServer.addTask(t);
    }
}
